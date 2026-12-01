package com.example.paymentserviceproject.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.atomic.AtomicReference;

/**
 * The per-booking lock in Redis, so a charge and the refunds of the same booking
 * never run at the same time. A charge in progress is shown by this lock. While
 * it is held, it renews itself every few seconds, so it never expires in the
 * middle of an operation; if its holder crashes, it expires by itself after a
 * short time. A Redis failure while taking the lock throws
 * {@code DataAccessException}; taking it once the renewal scheduler was shut
 * down throws {@code TaskRejectedException}, as its renewal can no longer be scheduled.
 */
@Component
public class PaymentLock {

    private static final Logger log = LoggerFactory.getLogger(PaymentLock.class);
    private static final String LOCK_KEY_PREFIX = "payment:lock:";

    // How long a lock outlives a holder that crashed. While held, it is renewed long before it expires
    private static final Duration LOCK_TTL = Duration.ofSeconds(10);
    private static final long LOCK_TTL_MILLIS = LOCK_TTL.toMillis();
    private static final String LOCK_TTL_MILLIS_TEXT = String.valueOf(LOCK_TTL_MILLIS);

    // About a third of the TTL, so even two failed renewals in a row do not let the lock expire
    private static final Duration LOCK_RENEWAL_INTERVAL = Duration.ofSeconds(3);

    // What the extend script answers when the lock was still ours and got its new TTL
    private static final Long LOCK_EXTENDED = 1L;

    // Deletes the key only if it still holds our token, in one atomic step, so a lock taken by
    // another request after ours expired is never deleted. KEYS[1] = the lock key, ARGV[1] = our token
    private static final String RELEASE_IF_OWNER_LUA = """
            if redis.call('get', KEYS[1]) == ARGV[1] then
                return redis.call('del', KEYS[1])
            end
            return 0
            """;
    private static final RedisScript<Long> RELEASE_IF_OWNER_SCRIPT = new DefaultRedisScript<>(RELEASE_IF_OWNER_LUA, Long.class);

    // Gives the key a new TTL only if it still holds our token, in one atomic step. pexpire never brings back a
    // lock that was released. KEYS[1] = the lock key, ARGV[1] = our token, ARGV[2] = the TTL in milliseconds
    private static final String EXTEND_IF_OWNER_LUA = """
            if redis.call('get', KEYS[1]) == ARGV[1] then
                return redis.call('pexpire', KEYS[1], ARGV[2])
            end
            return 0
            """;
    private static final RedisScript<Long> EXTEND_IF_OWNER_SCRIPT = new DefaultRedisScript<>(EXTEND_IF_OWNER_LUA, Long.class);

    private final StringRedisTemplate redisTemplate;
    private final ThreadPoolTaskScheduler renewalScheduler;

    /**
     * @param redisTemplate    access to the payment-service's Redis
     * @param renewalScheduler runs the renewals of held locks
     */
    public PaymentLock(StringRedisTemplate redisTemplate, ThreadPoolTaskScheduler renewalScheduler){
        this.redisTemplate = redisTemplate;
        this.renewalScheduler = renewalScheduler;
    }

    /**
     * Takes the booking's lock, if nobody holds it (atomic SET NX with a TTL), and
     * starts renewing it. Never waits.
     *
     * @param bookingId the booking to lock
     * @return the held lock, or empty if someone else holds it
     */
    public Optional<HeldPaymentLock> tryAcquire(UUID bookingId){
        String lockKey = lockKeyFor(bookingId);
        String lockToken = UUID.randomUUID().toString();
        // A Boolean that can be null, so it is compared with TRUE instead of unboxed
        Boolean isAcquired = redisTemplate.opsForValue().setIfAbsent(lockKey, lockToken, LOCK_TTL);
        if (!Boolean.TRUE.equals(isAcquired)) return Optional.empty();
        HeldPaymentLock heldLock = startRenewal(bookingId, lockKey, lockToken);
        return Optional.of(heldLock);
    }

    /**
     * Stops renewing the booking's lock and releases it, but only if it is still
     * held with its token. Never throws: the caller's outcome is already decided,
     * and a lock that could not be released expires by itself after its TTL.
     *
     * @param heldLock the lock returned by {@link #tryAcquire(UUID)}
     */
    public void release(HeldPaymentLock heldLock){
        ScheduledFuture<?> renewal = heldLock.renewal();
        renewal.cancel(false);
        UUID bookingId = heldLock.bookingId();
        String lockKey = lockKeyFor(bookingId);
        deleteIfStillHeld(lockKey, heldLock.lockToken());
    }

    /**
     * Schedules the renewal of a lock that was just taken. If scheduling fails,
     * the lock is released before the failure is thrown, so it is never left
     * without a renewal.
     *
     * @param bookingId the locked booking
     * @param lockKey   the lock's key
     * @param lockToken the token that proves this holder took the lock
     * @return the held lock
     */
    private HeldPaymentLock startRenewal(UUID bookingId, String lockKey, String lockToken){
        // The task needs its own future to stop itself when the lock was lost; it is set right after scheduling
        AtomicReference<ScheduledFuture<?>> renewalHolder = new AtomicReference<>();
        Runnable renewalTask = () -> extendIfStillHeld(lockKey, lockToken, renewalHolder);
        // Read from the scheduler's own clock, as the scheduler turns the start time back into a delay with it
        Instant now = renewalScheduler.getClock().instant();
        Instant firstRenewalAt = now.plus(LOCK_RENEWAL_INTERVAL);
        try {
            ScheduledFuture<?> renewal = renewalScheduler.scheduleWithFixedDelay(renewalTask, firstRenewalAt,
                    LOCK_RENEWAL_INTERVAL);
            renewalHolder.set(renewal);
            return new HeldPaymentLock(bookingId, lockToken, renewal);
        } catch (RuntimeException ex){
            deleteIfStillHeld(lockKey, lockToken);
            throw ex;
        }
    }

    /**
     * Gives a held lock a new TTL. Runs on the renewal scheduler, so it never
     * throws: a thrown exception would silently stop all its later runs. Any
     * failure is logged, and the next run tries again. If the
     * lock was lost (another holder took it after it expired), the renewal stops
     * itself; that is logged, as nothing else records it. A lock released while
     * this run was underway is not lost, so it is not logged.
     *
     * @param lockKey       the lock's key
     * @param lockToken     the token that proves this holder took the lock
     * @param renewalHolder the renewal's own future, to stop it when the lock was lost
     */
    private void extendIfStillHeld(String lockKey, String lockToken,
                                   AtomicReference<ScheduledFuture<?>> renewalHolder){
        List<String> lockKeys = List.of(lockKey);
        try {
            Long extendResult = redisTemplate.execute(EXTEND_IF_OWNER_SCRIPT, lockKeys, lockToken, LOCK_TTL_MILLIS_TEXT);
            boolean isStillHeld = LOCK_EXTENDED.equals(extendResult);
            if (isStillHeld) return;
            ScheduledFuture<?> renewal = renewalHolder.get();
            // Cancelled by release: the operation finished and deleted the lock during this run
            boolean isReleased = renewal != null && renewal.isCancelled();
            if (isReleased) return;
            log.warn("Payment lock {} was lost before its operation finished", lockKey);
            if (renewal != null) renewal.cancel(false);
        } catch (RuntimeException ex){
            // The scheduler's boundary, so every failure is caught (e.g. a stopped connection factory throws
            // IllegalStateException). The next run tries again; the TTL covers two failed renewals in a row
            log.warn("Could not renew the payment lock {}", lockKey, ex);
        }
    }

    /**
     * Deletes the lock's key, but only if it still holds the token. Never throws.
     *
     * @param lockKey   the lock's key
     * @param lockToken the token that proves this holder took the lock
     */
    private void deleteIfStillHeld(String lockKey, String lockToken){
        List<String> lockKeys = List.of(lockKey);
        try {
            redisTemplate.execute(RELEASE_IF_OWNER_SCRIPT, lockKeys, lockToken);
        } catch (DataAccessException ex){
            log.warn("Could not release the payment lock {}", lockKey, ex);
        }
    }

    /**
     * @param bookingId the booking
     * @return the key of the booking's lock
     */
    private static String lockKeyFor(UUID bookingId){
        return LOCK_KEY_PREFIX + bookingId;
    }
}

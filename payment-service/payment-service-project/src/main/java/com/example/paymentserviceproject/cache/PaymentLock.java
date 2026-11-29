package com.example.paymentserviceproject.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * The per-booking lock in Redis, so a charge and the refunds of the same booking
 * never run at the same time. It only stops things happening at the same time:
 * a later second charge or refund is stopped by the database. A Redis failure
 * while taking the lock throws {@code DataAccessException}.
 */
@Component
public class PaymentLock {

    private static final Logger log = LoggerFactory.getLogger(PaymentLock.class);
    private static final String LOCK_KEY_PREFIX = "payment:lock:";
    
    // Removes a lock whose holder crashed. Longer than the slowest charge (15 s)
    private static final Duration LOCK_TTL = Duration.ofSeconds(30);
    
    // Deletes the key only if it still holds our token, in one atomic step, so a lock taken by
    // another request after ours expired is never deleted. KEYS[1] = the lock key, ARGV[1] = our token
    private static final String RELEASE_IF_OWNER_LUA = """
            if redis.call('get', KEYS[1]) == ARGV[1] then
                return redis.call('del', KEYS[1])
            end
            return 0
            """;
    private static final RedisScript<Long> RELEASE_IF_OWNER_SCRIPT = new DefaultRedisScript<>(RELEASE_IF_OWNER_LUA, Long.class);

    private final StringRedisTemplate redisTemplate;

    /**
     * @param redisTemplate access to the payment-service's Redis
     */
    public PaymentLock(StringRedisTemplate redisTemplate){
        this.redisTemplate = redisTemplate;
    }

    /**
     * Takes the booking's lock, if nobody holds it (atomic SET NX with a TTL). Never waits.
     *
     * @param bookingId the booking to lock
     * @return the token that proves this request holds the lock, or empty if someone else holds it
     */
    public Optional<String> tryAcquire(UUID bookingId){
        String lockKey = lockKeyFor(bookingId);
        String lockToken = UUID.randomUUID().toString();
        
        // A Boolean that can be null, so it is compared with TRUE instead of unboxed
        Boolean isAcquired = redisTemplate.opsForValue().setIfAbsent(lockKey, lockToken, LOCK_TTL);
        if (!Boolean.TRUE.equals(isAcquired)) return Optional.empty();
        return Optional.of(lockToken);
    }

    /**
     * Releases the booking's lock, but only if it is still held with the given token.
     * Never throws: the caller's outcome is already decided, and a lock that could
     * not be released expires by itself after its TTL.
     *
     * @param bookingId the locked booking
     * @param lockToken the token returned by {@link #tryAcquire(UUID)}
     */
    public void release(UUID bookingId, String lockToken){
        String lockKey = lockKeyFor(bookingId);
        List<String> lockKeys = List.of(lockKey);
        try {
            redisTemplate.execute(RELEASE_IF_OWNER_SCRIPT, lockKeys, lockToken);
        } catch (DataAccessException ex){
            log.warn("Could not release the payment lock for booking {}", bookingId, ex);
        }
    }

    private static String lockKeyFor(UUID bookingId){
        return LOCK_KEY_PREFIX + bookingId;
    }
}

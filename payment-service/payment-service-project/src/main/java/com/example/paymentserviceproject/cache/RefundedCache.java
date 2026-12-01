package com.example.paymentserviceproject.cache;

import com.example.paymentserviceproject.model.Payment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

/**
 * Remembers for a while which bookings, rooms and extras were refunded from which
 * payment, so a retry never refunds them twice. Needed when a refund succeeded
 * but saving its record failed: the retry then only saves the record. The refund
 * tables are the lasting record; a flag only covers the time until it is saved.
 * Each flag is keyed by the payment and the refunded booking, room or extra, so a
 * new payment of a refunded booking starts with no flags. Each kind of refund has
 * its own key prefix, so a part's refund never hides its booking's.
 */
@Component
public class RefundedCache {

    private static final Logger log = LoggerFactory.getLogger(RefundedCache.class);
    private static final String BOOKING_REFUNDED_KEY_PREFIX = "payment:refunded:booking:";
    private static final String ITEM_REFUNDED_KEY_PREFIX = "payment:refunded:item:";
    private static final String ADDON_REFUNDED_KEY_PREFIX = "payment:refunded:addon:";
    private static final String KEY_SEPARATOR = ":";

    // A booking's flag: only whether the key exists matters, the value is never read
    private static final String REFUNDED_MARKER = "1";

    // Outlives every redelivery of an event whose offset was not committed: the 3 tries 5 s apart,
    // a rebalance, or an instance restart
    private static final Duration REFUNDED_FLAG_TTL = Duration.ofHours(24);

    private final StringRedisTemplate redisTemplate;

    /**
     * @param redisTemplate access to the payment-service's Redis
     */
    public RefundedCache(StringRedisTemplate redisTemplate){
        this.redisTemplate = redisTemplate;
    }

    /**
     * A Redis failure throws {@code DataAccessException}, so the event is retried:
     * nothing has been refunded yet when this is asked.
     *
     * @param paidPayment the booking's payment
     * @return true if an earlier try refunded the booking from this payment
     */
    public boolean isBookingRefunded(Payment paidPayment){
        String refundedKey = bookingRefundedKeyFor(paidPayment);
        // A Boolean that can be null, so it is compared with TRUE instead of unboxed
        Boolean isFlagged = redisTemplate.hasKey(refundedKey);
        return Boolean.TRUE.equals(isFlagged);
    }

    /**
     * Flags the booking's refund as made. Never throws: a failed flag only
     * matters if saving the refund's record fails too.
     *
     * @param paidPayment the payment the booking was refunded from
     */
    public void markBookingRefunded(Payment paidPayment){
        String refundedKey = bookingRefundedKeyFor(paidPayment);
        flagRefunded(refundedKey, REFUNDED_MARKER);
    }

    /**
     * The amount a room was refunded by an earlier try. The retry saves the
     * record with this amount: what is left of the payment may have changed
     * meanwhile, as other parts of the booking can be refunded between tries.
     *
     * @param paidPayment the room's payment
     * @param itemId      the room
     * @return the refunded amount, or empty if no earlier try refunded the room from this payment
     * @see #refundedAmountAt(String)
     */
    public Optional<Integer> refundedItemAmount(Payment paidPayment, UUID itemId){
        String refundedKey = refundedKeyFor(ITEM_REFUNDED_KEY_PREFIX, paidPayment, itemId);
        return refundedAmountAt(refundedKey);
    }

    /**
     * Flags the room's refund as made, with the amount refunded. Never throws: a
     * failed flag only matters if saving the refund's record fails too.
     *
     * @param paidPayment  the payment the room was refunded from
     * @param itemId       the refunded room
     * @param refundAmount the amount refunded
     */
    public void markItemRefunded(Payment paidPayment, UUID itemId, int refundAmount){
        String refundedKey = refundedKeyFor(ITEM_REFUNDED_KEY_PREFIX, paidPayment, itemId);
        flagRefundAmount(refundedKey, refundAmount);
    }

    /**
     * The amount an extra was refunded by an earlier try. The retry saves the
     * record with this amount: what is left of the payment may have changed
     * meanwhile, as other parts of the booking can be refunded between tries.
     *
     * @param paidPayment the extra's payment
     * @param addonId     the extra
     * @return the refunded amount, or empty if no earlier try refunded the extra from this payment
     * @see #refundedAmountAt(String)
     */
    public Optional<Integer> refundedAddonAmount(Payment paidPayment, UUID addonId){
        String refundedKey = refundedKeyFor(ADDON_REFUNDED_KEY_PREFIX, paidPayment, addonId);
        return refundedAmountAt(refundedKey);
    }

    /**
     * Flags the extra's refund as made, with the amount refunded. Never throws: a
     * failed flag only matters if saving the refund's record fails too.
     *
     * @param paidPayment  the payment the extra was refunded from
     * @param addonId      the refunded extra
     * @param refundAmount the amount refunded
     */
    public void markAddonRefunded(Payment paidPayment, UUID addonId, int refundAmount){
        String refundedKey = refundedKeyFor(ADDON_REFUNDED_KEY_PREFIX, paidPayment, addonId);
        flagRefundAmount(refundedKey, refundAmount);
    }

    /**
     * Reads the amount stored in a part's refunded flag. A Redis failure throws
     * {@code DataAccessException}, so the event is retried. A stored value that is
     * not a number throws {@code NumberFormatException}: the flag is corrupt, so
     * the event is retried and then moved to its dead-letter topic rather than
     * guessed at.
     *
     * @param refundedKey the part's flag key
     * @return the refunded amount, or empty if the part is not flagged
     */
    private Optional<Integer> refundedAmountAt(String refundedKey){
        String refundedAmountText = redisTemplate.opsForValue().get(refundedKey);
        if (refundedAmountText == null) return Optional.empty();
        int refundedAmount = Integer.parseInt(refundedAmountText);
        return Optional.of(refundedAmount);
    }

    /**
     * Stores the refunded amount in a part's refunded flag. Never throws.
     *
     * @param refundedKey  the part's flag key
     * @param refundAmount the amount refunded
     */
    private void flagRefundAmount(String refundedKey, int refundAmount){
        String refundAmountText = String.valueOf(refundAmount);
        flagRefunded(refundedKey, refundAmountText);
    }

    /**
     * The booking id adds nothing to the payment id (a payment has one booking),
     * but keeps the key readable in redis-cli and shaped like the part keys.
     *
     * @param paidPayment the booking's payment
     * @return the key of the booking's refunded flag for this payment
     */
    private static String bookingRefundedKeyFor(Payment paidPayment){
        UUID bookingId = paidPayment.getBookingId();
        return refundedKeyFor(BOOKING_REFUNDED_KEY_PREFIX, paidPayment, bookingId);
    }

    /**
     * Builds a refunded flag's key: {@code <prefix><paymentId>:<refundedId>}.
     *
     * @param keyPrefix   the prefix of the refund's kind
     * @param paidPayment the payment refunded from
     * @param refundedId  the refunded booking, room or extra
     * @return the flag's key
     */
    private static String refundedKeyFor(String keyPrefix, Payment paidPayment, UUID refundedId){
        UUID paymentId = paidPayment.getPaymentId();
        return keyPrefix + paymentId + KEY_SEPARATOR + refundedId;
    }

    /**
     * Sets a refunded flag for {@link #REFUNDED_FLAG_TTL}. A Redis failure is
     * logged and not thrown: the flag is only a guard for a later retry.
     *
     * @param refundedKey the flag's key
     * @param flagValue   the flag's value
     */
    private void flagRefunded(String refundedKey, String flagValue){
        try {
            redisTemplate.opsForValue().set(refundedKey, flagValue, REFUNDED_FLAG_TTL);
        } catch (DataAccessException ex){
            // The key holds only an id, never card data
            log.warn("Could not set the refunded flag {}", refundedKey, ex);
        }
    }
}

package com.example.paymentserviceproject.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

/**
 * Remembers for a while which bookings, rooms and extras were refunded, so a
 * retry never refunds them twice. Needed when a refund succeeded but saving its
 * record failed: the retry then only saves the record. The refund tables are the
 * lasting record; a flag only covers the time until it is saved. Each kind of
 * refund has its own key prefix, so a part's refund never hides its booking's.
 */
@Component
public class RefundedCache {

    private static final Logger log = LoggerFactory.getLogger(RefundedCache.class);
    private static final String BOOKING_REFUNDED_KEY_PREFIX = "payment:refunded:booking:";
    private static final String ITEM_REFUNDED_KEY_PREFIX = "payment:refunded:item:";
    private static final String ADDON_REFUNDED_KEY_PREFIX = "payment:refunded:addon:";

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
     * @param bookingId the booking
     * @return true if the booking's refund was made by an earlier try
     */
    public boolean isBookingRefunded(UUID bookingId){
        String refundedKey = bookingRefundedKeyFor(bookingId);
        // A Boolean that can be null, so it is compared with TRUE instead of unboxed
        Boolean isFlagged = redisTemplate.hasKey(refundedKey);
        return Boolean.TRUE.equals(isFlagged);
    }

    /**
     * Flags the booking's refund as made. Never throws: a failed flag only
     * matters if saving the refund's record fails too.
     *
     * @param bookingId the refunded booking
     */
    public void markBookingRefunded(UUID bookingId){
        String refundedKey = bookingRefundedKeyFor(bookingId);
        flagRefunded(refundedKey, REFUNDED_MARKER);
    }

    /**
     * The amount a room was refunded by an earlier try. The retry saves the
     * record with this amount: what is left of the payment may have changed
     * meanwhile, as other parts of the booking can be refunded between tries.
     *
     * @param itemId the room
     * @return the refunded amount, or empty if no earlier try refunded the room
     * @see #refundedAmountAt(String)
     */
    public Optional<Integer> refundedItemAmount(UUID itemId){
        String refundedKey = itemRefundedKeyFor(itemId);
        return refundedAmountAt(refundedKey);
    }

    /**
     * Flags the room's refund as made, with the amount refunded. Never throws: a
     * failed flag only matters if saving the refund's record fails too.
     *
     * @param itemId       the refunded room
     * @param refundAmount the amount refunded
     */
    public void markItemRefunded(UUID itemId, int refundAmount){
        String refundedKey = itemRefundedKeyFor(itemId);
        flagRefundAmount(refundedKey, refundAmount);
    }

    /**
     * The amount an extra was refunded by an earlier try. The retry saves the
     * record with this amount: what is left of the payment may have changed
     * meanwhile, as other parts of the booking can be refunded between tries.
     *
     * @param addonId the extra
     * @return the refunded amount, or empty if no earlier try refunded the extra
     * @see #refundedAmountAt(String)
     */
    public Optional<Integer> refundedAddonAmount(UUID addonId){
        String refundedKey = addonRefundedKeyFor(addonId);
        return refundedAmountAt(refundedKey);
    }

    /**
     * Flags the extra's refund as made, with the amount refunded. Never throws: a
     * failed flag only matters if saving the refund's record fails too.
     *
     * @param addonId      the refunded extra
     * @param refundAmount the amount refunded
     */
    public void markAddonRefunded(UUID addonId, int refundAmount){
        String refundedKey = addonRefundedKeyFor(addonId);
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
     * @param bookingId the booking
     * @return the key of the booking's refunded flag
     */
    private static String bookingRefundedKeyFor(UUID bookingId){
        return BOOKING_REFUNDED_KEY_PREFIX + bookingId;
    }

    /**
     * @param itemId the room
     * @return the key of the room's refunded flag
     */
    private static String itemRefundedKeyFor(UUID itemId){
        return ITEM_REFUNDED_KEY_PREFIX + itemId;
    }

    /**
     * @param addonId the extra
     * @return the key of the extra's refunded flag
     */
    private static String addonRefundedKeyFor(UUID addonId){
        return ADDON_REFUNDED_KEY_PREFIX + addonId;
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

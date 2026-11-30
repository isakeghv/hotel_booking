package com.example.paymentserviceproject.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.UUID;

/**
 * Remembers for a while that a booking's refund was made, so a retry never
 * refunds it twice. Needed when the refund succeeded but saving its record
 * failed: the retry then only saves the record. {@code booking_refunds} is the
 * lasting record; this flag only covers the time until it is saved.
 */
@Component
public class RefundedBookingCache {

    private static final Logger log = LoggerFactory.getLogger(RefundedBookingCache.class);
    private static final String REFUNDED_KEY_PREFIX = "payment:refunded:booking:";
    
    // Only whether the key exists matters: the value is never read and holds no data
    private static final String REFUNDED_MARKER = "1";
    
    // Outlives every redelivery of an event whose offset was not committed: the 3 tries 5 s apart,
    // a rebalance, or an instance restart
    private static final Duration REFUNDED_FLAG_TTL = Duration.ofHours(24);

    private final StringRedisTemplate redisTemplate;

    /**
     * @param redisTemplate access to the payment-service's Redis
     */
    public RefundedBookingCache(StringRedisTemplate redisTemplate){
        this.redisTemplate = redisTemplate;
    }

    /**
     * A Redis failure throws {@code DataAccessException}, so the event is retried:
     * nothing has been refunded yet when this is asked.
     *
     * @param bookingId the booking
     * @return true if the booking's refund was made by an earlier try
     */
    public boolean isRefunded(UUID bookingId){
        String refundedKey = refundedKeyFor(bookingId);
        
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
    public void markRefunded(UUID bookingId){
        String refundedKey = refundedKeyFor(bookingId);
        try {
            redisTemplate.opsForValue().set(refundedKey, REFUNDED_MARKER, REFUNDED_FLAG_TTL);
        } catch (DataAccessException ex){
            log.warn("Could not flag booking {} as refunded", bookingId, ex);
        }
    }

    private static String refundedKeyFor(UUID bookingId){
        return REFUNDED_KEY_PREFIX + bookingId;
    }
}

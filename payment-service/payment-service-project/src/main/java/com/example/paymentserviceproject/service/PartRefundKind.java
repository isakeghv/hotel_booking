package com.example.paymentserviceproject.service;

import com.example.paymentserviceproject.dto.event.PartCancelledEvent;
import com.example.paymentserviceproject.model.Payment;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * The steps of a part refund that differ between a room and an extra: their own
 * refund table and their own refunded flag. The rest of the flow is shared in
 * {@link PartRefundService}. The implementations are called directly, not
 * through a Spring proxy, so none of these methods may rely on {@code @Transactional}.
 */
public interface PartRefundKind {

    /**
     * @param partId the room's or extra's id
     * @return true if the part already has its own refund record
     */
    boolean isRefundRecorded(UUID partId);

    /**
     * The amount an earlier try refunded but could not record. A Redis failure
     * throws {@code DataAccessException}, so the event is retried.
     *
     * @param partId the room's or extra's id
     * @return the refunded amount, or empty if no earlier try refunded the part
     */
    Optional<Integer> earlierRefundAmount(UUID partId);

    /**
     * Remembers the refunded amount in the part's refunded flag, so a retry only
     * saves the record. Never throws.
     *
     * @param partId       the refunded room's or extra's id
     * @param refundAmount the amount refunded
     */
    void rememberRefundAmount(UUID partId, int refundAmount);

    /**
     * Saves the part's refund record at once (saveAndFlush), so a refused row
     * throws {@code DataIntegrityViolationException} here.
     *
     * @param partCancelledEvent the part's cancellation
     * @param paidPayment        the payment refunded
     * @param refundAmount       what was refunded
     * @param recordedAt         when the refund was recorded
     */
    void saveRefundRecord(PartCancelledEvent partCancelledEvent, Payment paidPayment, int refundAmount,
                          Instant recordedAt);
}

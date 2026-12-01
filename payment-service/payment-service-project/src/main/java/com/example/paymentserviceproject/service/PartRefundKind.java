package com.example.paymentserviceproject.service;

import com.example.paymentserviceproject.dto.event.PartCancelledEvent;
import com.example.paymentserviceproject.model.Payment;

import java.util.Optional;
import java.util.UUID;

/**
 * The steps of a part refund that differ between a room and an extra: their own
 * refund table and their own refunded flag. The rest of the flow is shared in
 * {@link PartRefundService}. The implementations are called directly, not
 * through a Spring proxy, so none of these methods may rely on
 * {@code @Transactional}: the record's transaction is in {@link RefundRecordService}.
 */
public interface PartRefundKind {

    /**
     * @param paidPayment the part's payment
     * @param partId      the room's or extra's id
     * @return true if the part was already refunded from this payment
     */
    boolean isRefundRecorded(Payment paidPayment, UUID partId);

    /**
     * The amount an earlier try refunded but could not record. A Redis failure
     * throws {@code DataAccessException}, so the event is retried.
     *
     * @param paidPayment the part's payment
     * @param partId      the room's or extra's id
     * @return the refunded amount, or empty if no earlier try refunded the part from this payment
     */
    Optional<Integer> earlierRefundAmount(Payment paidPayment, UUID partId);

    /**
     * Remembers the refunded amount in the part's refunded flag, so a retry only
     * saves the record. Never throws.
     *
     * @param paidPayment  the payment the part was refunded from
     * @param partId       the refunded room's or extra's id
     * @param refundAmount the amount refunded
     */
    void rememberRefundAmount(Payment paidPayment, UUID partId, int refundAmount);

    /**
     * Saves the part's refund record. A database failure throws
     * {@code DataAccessException}, so the event is retried.
     *
     * @param partCancelledEvent the part's cancellation
     * @param paidPayment        the payment refunded
     * @param refundAmount       what was refunded
     */
    void saveRefundRecord(PartCancelledEvent partCancelledEvent, Payment paidPayment, int refundAmount);
}

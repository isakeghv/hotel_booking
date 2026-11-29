package com.example.paymentserviceproject.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * A refund event that failed its last retry and was moved to its dead-letter
 * topic. Kept for a later fallback, with what is needed to decide the refund
 * again.
 */
@Entity
@Table(name = "failed_refunds")
public class FailedRefund extends AssignedIdEntity {

    // Created when the failed refund is constructed. A booking can fail more than once
    @Id
    private UUID failedRefundId;

    // The booking-service's bookingId. Only stored, there is no foreign key across services
    @Column(nullable = false)
    private UUID bookingId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "payment_id", nullable = false)
    private Payment payment;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RefundType refundType;

    // The refund that was asked for: the event's amount
    @Column(nullable = false)
    private int amount;

    @Column(nullable = false)
    private Instant cancelledAt;

    @Column(nullable = false)
    private boolean ignoreRefundDeadline;

    @Column(nullable = false)
    private Instant failedAt;

    /**
     * Required by JPA.
     */
    protected FailedRefund(){}

    /**
     * Creates a failed refund with a new id.
     *
     * @param bookingId            the booking the refund was for
     * @param payment              the booking's payment
     * @param refundType           what the refund was for
     * @param amount               the refund that was asked for
     * @param cancelledAt          when it was cancelled
     * @param ignoreRefundDeadline whether staff asked to ignore the 48 h rule
     * @param failedAt             when the last retry failed
     */
    public FailedRefund(UUID bookingId, Payment payment, RefundType refundType, int amount,
                        Instant cancelledAt, boolean ignoreRefundDeadline, Instant failedAt){
        this.failedRefundId = UUID.randomUUID();
        this.bookingId = bookingId;
        this.payment = payment;
        this.refundType = refundType;
        this.amount = amount;
        this.cancelledAt = cancelledAt;
        this.ignoreRefundDeadline = ignoreRefundDeadline;
        this.failedAt = failedAt;
    }

    /**
     * @return the failed refund's id, the id Spring Data uses
     */
    @Override
    public UUID getId(){
        return failedRefundId;
    }
}

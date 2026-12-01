package com.example.paymentserviceproject.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
 * again. What it was for is in its kind table, e.g. {@link FailedBookingRefund}.
 */
@Entity
@Table(name = "failed_refunds")
public class FailedRefund extends AssignedIdEntity {

    // Created when the failed refund is constructed
    @Id
    private UUID failedRefundId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "payment_id", nullable = false)
    private Payment payment;

    // The refund that was asked for: the event's amount (for a booking that could not be saved: what the payment charged)
    @Column(nullable = false)
    private int amount;

    // When it was cancelled, or when the booking's save failed
    @Column(nullable = false)
    private Instant cancelledAt;

    // Whether the 48 h rule is ignored: staff asked, or the booking could not be saved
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
     * @param payment              the payment the refund was for
     * @param amount               the refund that was asked for
     * @param cancelledAt          when it was cancelled, or when the booking's save failed
     * @param ignoreRefundDeadline whether the 48 h rule is ignored (staff asked, or the booking could not be saved)
     * @param failedAt             when the last retry failed
     */
    public FailedRefund(Payment payment, int amount, Instant cancelledAt, boolean ignoreRefundDeadline,
                        Instant failedAt){
        this.failedRefundId = UUID.randomUUID();
        this.payment = payment;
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

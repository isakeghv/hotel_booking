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
 * A refund that moved money: what every refund has in common. What it was for is
 * in its kind table ({@link BookingRefund}, {@link ItemRefund} or
 * {@link AddonRefund}), saved in the same transaction.
 */
@Entity
@Table(name = "refunds")
public class Refund extends AssignedIdEntity {

    // Created when the refund is constructed
    @Id
    private UUID refundId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "payment_id", nullable = false)
    private Payment payment;

    // Whole units of the payment's currency, never more than is left of the payment
    @Column(nullable = false)
    private int amount;

    // When it was cancelled (the time the 48 h rule was applied to), or when the booking's save failed
    @Column(nullable = false)
    private Instant cancelledAt;

    // Whether the 48 h rule was ignored: staff asked, or the booking could not be saved
    @Column(nullable = false)
    private boolean ignoreRefundDeadline;

    @Column(nullable = false)
    private Instant createdAt;

    /**
     * Required by JPA.
     */
    protected Refund(){}

    /**
     * Creates a refund with a new id.
     *
     * @param payment              the payment refunded
     * @param amount               what was refunded
     * @param cancelledAt          when it was cancelled, or when the booking's save failed
     * @param ignoreRefundDeadline whether the 48 h rule was ignored (staff asked, or the booking could not be saved)
     * @param createdAt            when the refund was recorded
     */
    public Refund(Payment payment, int amount, Instant cancelledAt, boolean ignoreRefundDeadline,
                  Instant createdAt){
        this.refundId = UUID.randomUUID();
        this.payment = payment;
        this.amount = amount;
        this.cancelledAt = cancelledAt;
        this.ignoreRefundDeadline = ignoreRefundDeadline;
        this.createdAt = createdAt;
    }

    /**
     * @return the refund's id, the id Spring Data uses
     */
    @Override
    public UUID getId(){
        return refundId;
    }
}

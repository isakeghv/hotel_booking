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
 * A refunded extra on a room. Only refunded extras get a row, so an extra was
 * refunded exactly when it has one. The database refuses a second row for the
 * same extra: it extends {@link AssignedIdEntity}, so saving a new one is
 * always an insert, never an update of the existing row.
 */
@Entity
@Table(name = "addon_refunds")
public class AddonRefund extends AssignedIdEntity {

    // The booking-service's addonId. Only stored, there is no foreign key across services
    @Id
    private UUID addonId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "payment_id", nullable = false)
    private Payment payment;

    // Whole units of the payment's currency, never more than is left of the payment
    @Column(nullable = false)
    private int amount;

    // The time the 48 h rule was applied to
    @Column(nullable = false)
    private Instant cancelledAt;

    @Column(nullable = false)
    private boolean ignoreRefundDeadline;

    @Column(nullable = false)
    private Instant createdAt;

    /**
     * Required by JPA.
     */
    protected AddonRefund(){}

    /**
     * Creates the refund of a cancelled extra.
     *
     * @param addonId              the cancelled extra
     * @param payment              the payment refunded
     * @param amount               what was refunded
     * @param cancelledAt          when the extra was cancelled
     * @param ignoreRefundDeadline whether staff asked to ignore the 48 h rule
     * @param createdAt            when the refund was recorded
     */
    public AddonRefund(UUID addonId, Payment payment, int amount, Instant cancelledAt,
                       boolean ignoreRefundDeadline, Instant createdAt){
        this.addonId = addonId;
        this.payment = payment;
        this.amount = amount;
        this.cancelledAt = cancelledAt;
        this.ignoreRefundDeadline = ignoreRefundDeadline;
        this.createdAt = createdAt;
    }

    /**
     * @return the refunded extra's id, the id Spring Data uses
     */
    @Override
    public UUID getId(){
        return addonId;
    }
}

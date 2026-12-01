package com.example.paymentserviceproject.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.util.UUID;

/**
 * Says that a failed refund was for one extra (a cancelled extra).
 */
@Entity
@Table(name = "failed_addon_refund")
public class FailedAddonRefund {

    // The same id as its failed refund, taken from it when saved (@MapsId)
    @Id
    private UUID failedRefundId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "failed_refund_id")
    private FailedRefund failedRefund;

    // The booking-service's addonId. Not unique: an extra can fail more than once
    @Column(nullable = false)
    private UUID addonId;

    /**
     * Required by JPA.
     */
    protected FailedAddonRefund(){}

    /**
     * @param failedRefund the failed refund, saved in the same transaction (its id is copied by @MapsId)
     * @param addonId      the extra it was for
     */
    public FailedAddonRefund(FailedRefund failedRefund, UUID addonId){
        this.failedRefund = failedRefund;
        this.addonId = addonId;
    }
}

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
 * Says that a failed refund was for one room (a cancelled room).
 */
@Entity
@Table(name = "failed_item_refund")
public class FailedItemRefund {

    // The same id as its failed refund, taken from it when saved (@MapsId)
    @Id
    private UUID failedRefundId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "failed_refund_id")
    private FailedRefund failedRefund;

    // The booking-service's itemId. Not unique: a room can fail more than once
    @Column(nullable = false)
    private UUID itemId;

    /**
     * Required by JPA.
     */
    protected FailedItemRefund(){}

    /**
     * @param failedRefund the failed refund, saved in the same transaction (its id is copied by @MapsId)
     * @param itemId       the room it was for
     */
    public FailedItemRefund(FailedRefund failedRefund, UUID itemId){
        this.failedRefund = failedRefund;
        this.itemId = itemId;
    }
}

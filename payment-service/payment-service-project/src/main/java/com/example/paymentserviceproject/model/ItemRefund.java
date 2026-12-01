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
 * Says that a refund was for one room (a cancelled room, with its extras).
 */
@Entity
@Table(name = "item_refund")
public class ItemRefund {

    // The same id as its refund, taken from it when saved (@MapsId). Null until then, so it does not
    // extend AssignedIdEntity: Spring Data sees a null id as new and persists it
    @Id
    private UUID refundId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "refund_id")
    private Refund refund;

    // The booking-service's itemId. Not unique: a room can be refunded once per payment
    @Column(nullable = false)
    private UUID itemId;

    /**
     * Required by JPA.
     */
    protected ItemRefund(){}

    /**
     * @param refund the refund, saved in the same transaction (its id is copied by @MapsId)
     * @param itemId the room it was for
     */
    public ItemRefund(Refund refund, UUID itemId){
        this.refund = refund;
        this.itemId = itemId;
    }
}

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
 * Says that a refund was for a whole booking (a cancelled booking, or one that could not be saved).
 */
@Entity
@Table(name = "booking_refund")
public class BookingRefund {

    // The same id as its refund, taken from it when saved (@MapsId). Null until then, so it does not
    // extend AssignedIdEntity: Spring Data sees a null id as new and persists it
    @Id
    private UUID refundId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "refund_id")
    private Refund refund;

    // The booking-service's bookingId. Not unique: a booking can be refunded once per payment
    @Column(nullable = false)
    private UUID bookingId;

    /**
     * Required by JPA.
     */
    protected BookingRefund(){}

    /**
     * @param refund    the refund, saved in the same transaction (its id is copied by @MapsId)
     * @param bookingId the booking it was for
     */
    public BookingRefund(Refund refund, UUID bookingId){
        this.refund = refund;
        this.bookingId = bookingId;
    }
}

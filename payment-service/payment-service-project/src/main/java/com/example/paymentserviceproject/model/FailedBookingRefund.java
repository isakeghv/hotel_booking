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
 * Says that a failed refund was for a whole booking (a cancelled booking).
 */
@Entity
@Table(name = "failed_booking_refund")
public class FailedBookingRefund {

    // The same id as its failed refund, taken from it when saved (@MapsId)
    @Id
    private UUID failedRefundId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "failed_refund_id")
    private FailedRefund failedRefund;

    // The booking-service's bookingId. Not unique: a booking can fail more than once
    @Column(nullable = false)
    private UUID bookingId;

    /**
     * Required by JPA.
     */
    protected FailedBookingRefund(){}

    /**
     * @param failedRefund the failed refund, saved in the same transaction (its id is copied by @MapsId)
     * @param bookingId    the booking it was for
     */
    public FailedBookingRefund(FailedRefund failedRefund, UUID bookingId){
        this.failedRefund = failedRefund;
        this.bookingId = bookingId;
    }
}

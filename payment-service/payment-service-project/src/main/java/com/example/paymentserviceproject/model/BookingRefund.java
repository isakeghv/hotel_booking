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
 * A refunded booking. Only refunded bookings get a row, so a booking was
 * refunded exactly when it has one. The database refuses a second row for the
 * same booking: it extends {@link AssignedIdEntity}, so saving a new one is
 * always an insert, never an update of the existing row.
 */
@Entity
@Table(name = "booking_refunds")
public class BookingRefund extends AssignedIdEntity {

    // The booking-service's bookingId. Only stored, there is no foreign key across services
    @Id
    private UUID bookingId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "payment_id", nullable = false)
    private Payment payment;

    // Whole units of the payment's currency, never more than the payment charged
    @Column(nullable = false)
    private int amount;

    // When the booking was cancelled (the time the 48 h rule was applied to), or when its save failed
    @Column(nullable = false)
    private Instant cancelledAt;

    // Whether the 48 h rule is ignored: staff asked, or the booking could not be saved
    @Column(nullable = false)
    private boolean ignoreRefundDeadline;

    @Column(nullable = false)
    private Instant createdAt;

    /**
     * Required by JPA.
     */
    protected BookingRefund(){}

    /**
     * Creates the refund of a cancelled booking, or of a paid booking that could
     * not be saved.
     *
     * @param bookingId            the cancelled (or unsaved) booking
     * @param payment              the payment refunded
     * @param amount               what was refunded
     * @param cancelledAt          when the booking was cancelled, or when its save failed
     * @param ignoreRefundDeadline whether the 48 h rule is ignored (staff asked, or the booking could not be saved)
     * @param createdAt            when the refund was recorded
     */
    public BookingRefund(UUID bookingId, Payment payment, int amount, Instant cancelledAt,
                         boolean ignoreRefundDeadline, Instant createdAt){
        this.bookingId = bookingId;
        this.payment = payment;
        this.amount = amount;
        this.cancelledAt = cancelledAt;
        this.ignoreRefundDeadline = ignoreRefundDeadline;
        this.createdAt = createdAt;
    }

    /**
     * @return the refunded booking's id, the id Spring Data uses
     */
    @Override
    public UUID getId(){
        return bookingId;
    }
}

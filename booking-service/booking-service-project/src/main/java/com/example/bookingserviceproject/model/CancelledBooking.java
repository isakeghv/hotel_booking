package com.example.bookingserviceproject.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * A booking cancelled as a whole: all at once, or by cancelling its last
 * active room. Only cancelled bookings get a row, so a booking is cancelled
 * exactly when it has one. The database refuses a second row for the same booking.
 * <p>
 * The booking is an umbrella: its rooms and extras count as cancelled with it,
 * without rows of their own.
 */
@Entity
@Table(name = "cancelled_bookings")
public class CancelledBooking {

    // Identifies this cancellation inside the booking-service. The payment-service is told the booking_id instead
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID cancellationId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false, unique = true)
    private Booking booking;

    @Column(nullable = false)
    private Instant cancelledAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CancelledBy cancelledBy;

    // The staff member who cancelled. Null when the customer cancelled
    private UUID cancelledByStaffId;

    // True when staff cancelled with ignoreRefundDeadline=true (sent to the payment-service as ignoreRefundDeadline). Always false for customers
    @Column(nullable = false)
    private boolean refundDeadlineIgnored;

    /**
     * Required by JPA.
     */
    protected CancelledBooking(){}

    private CancelledBooking(Booking booking, Instant cancelledAt, CancelledBy cancelledBy,
                             UUID cancelledByStaffId, boolean refundDeadlineIgnored){
        this.booking = booking;
        booking.setCancellation(this);
        this.cancelledAt = cancelledAt;
        this.cancelledBy = cancelledBy;
        this.cancelledByStaffId = cancelledByStaffId;
        this.refundDeadlineIgnored = refundDeadlineIgnored;
    }

    /**
     * Creates the cancellation of a booking by its customer. The id is created when it is saved.
     *
     * @param booking     the cancelled booking
     * @param cancelledAt when it was cancelled
     * @return the cancellation, without a staff member, and with the refund deadline applying
     */
    public static CancelledBooking byCustomer(Booking booking, Instant cancelledAt){
        return new CancelledBooking(booking, cancelledAt, CancelledBy.CUSTOMER, null, false);
    }

    /**
     * Creates the cancellation of a booking by staff. The id is created when it is saved.
     *
     * @param booking               the cancelled booking
     * @param cancelledAt           when it was cancelled
     * @param staffId               the staff member who cancelled it
     * @param refundDeadlineIgnored true if staff chose to have it refunded regardless of the refund deadline
     * @return the cancellation
     */
    public static CancelledBooking byStaff(Booking booking, Instant cancelledAt, UUID staffId, boolean refundDeadlineIgnored){
        // The column allows null (for customers), so a missing staff member would otherwise be stored silently
        Objects.requireNonNull(staffId, "staffId");
        return new CancelledBooking(booking, cancelledAt, CancelledBy.STAFF, staffId, refundDeadlineIgnored);
    }

    public UUID getCancellationId(){
        return cancellationId;
    }

    public Booking getBooking(){
        return booking;
    }

    public Instant getCancelledAt(){
        return cancelledAt;
    }

    public CancelledBy getCancelledBy(){
        return cancelledBy;
    }

    public UUID getCancelledByStaffId(){
        return cancelledByStaffId;
    }

    public boolean isRefundDeadlineIgnored(){
        return refundDeadlineIgnored;
    }
}

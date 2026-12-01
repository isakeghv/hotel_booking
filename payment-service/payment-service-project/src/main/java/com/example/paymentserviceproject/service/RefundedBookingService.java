package com.example.paymentserviceproject.service;

import com.example.paymentserviceproject.cache.RefundedCache;
import com.example.paymentserviceproject.model.Payment;
import com.example.paymentserviceproject.repository.BookingRefundRepository;
import org.springframework.stereotype.Service;

/**
 * Tells whether a payment's booking was refunded as a whole: recorded, or
 * flagged by a try whose record failed. A refunded booking is over for that
 * payment: none of its parts is refunded after it, and a new charge makes a new
 * payment.
 */
@Service
public class RefundedBookingService {

    private final BookingRefundRepository bookingRefundRepository;
    private final RefundedCache refundedCache;

    /**
     * @param bookingRefundRepository the refunded bookings
     * @param refundedCache           remembers refunds made by earlier tries
     */
    public RefundedBookingService(BookingRefundRepository bookingRefundRepository, RefundedCache refundedCache){
        this.bookingRefundRepository = bookingRefundRepository;
        this.refundedCache = refundedCache;
    }

    /**
     * A Redis or database failure throws {@code DataAccessException}.
     *
     * @param paidPayment the booking's payment
     * @return true if the booking was refunded from this payment
     */
    public boolean isBookingRefunded(Payment paidPayment){
        boolean isBookingRecorded = bookingRefundRepository.existsByRefundPayment(paidPayment);
        return isBookingRecorded || refundedCache.isBookingRefunded(paidPayment);
    }
}

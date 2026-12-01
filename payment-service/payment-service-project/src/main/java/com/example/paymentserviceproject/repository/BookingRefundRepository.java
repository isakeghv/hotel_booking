package com.example.paymentserviceproject.repository;

import com.example.paymentserviceproject.model.BookingRefund;
import com.example.paymentserviceproject.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Refunds of whole bookings.
 */
public interface BookingRefundRepository extends JpaRepository<BookingRefund, UUID> {

    /**
     * A payment belongs to one booking, so this tells whether that booking was
     * refunded as a whole, for this payment.
     *
     * @param payment the payment
     * @return true if the payment has a booking refund
     */
    boolean existsByRefundPayment(Payment payment);
}

package com.example.paymentserviceproject.repository;

import com.example.paymentserviceproject.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Successful charges of bookings.
 */
public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    /**
     * Finds a booking's latest payment: the one a charge repeats and a refund
     * refunds. A booking is only charged again once its latest payment's booking
     * was refunded, so every earlier payment is closed.
     *
     * @param bookingId the booking
     * @return the booking's latest payment, or empty if it was never paid
     */
    Optional<Payment> findFirstByBookingIdOrderByCreatedAtDesc(UUID bookingId);
}

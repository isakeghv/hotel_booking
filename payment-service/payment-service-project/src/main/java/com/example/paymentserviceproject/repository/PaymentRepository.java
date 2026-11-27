package com.example.paymentserviceproject.repository;

import com.example.paymentserviceproject.model.Payment;
import com.example.paymentserviceproject.model.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Charge attempts.
 */
public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    /**
     * Finds a booking's payment with the given status. Only call it with
     * {@link PaymentStatus#SUCCESS}: the database allows at most one successful payment
     * per booking. The other statuses can match several rows, and then this throws
     * {@code IncorrectResultSizeDataAccessException}.
     *
     * @param bookingId the booking
     * @param status    the status to look for
     * @return the payment, or empty if the booking has none with that status
     */
    Optional<Payment> findByBookingIdAndStatus(UUID bookingId, PaymentStatus status);
}

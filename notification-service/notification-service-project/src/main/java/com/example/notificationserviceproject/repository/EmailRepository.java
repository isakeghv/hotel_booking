package com.example.notificationserviceproject.repository;

import com.example.notificationserviceproject.model.Email;
import com.example.notificationserviceproject.model.EmailStatus;
import com.example.notificationserviceproject.model.EmailType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Stores the emails the service has sent or attempted.
 */
public interface EmailRepository extends JpaRepository<Email, UUID> {

    /**
     * Checks whether an email of the given type and status already exists for a booking.
     *
     * @param bookingId the booking the email is about
     * @param type      the kind of email
     * @param status    the outcome to look for
     * @return {@code true} if such an email exists
     */
    boolean existsByBookingIdAndTypeAndStatus(UUID bookingId, EmailType type, EmailStatus status);
}

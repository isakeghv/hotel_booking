package com.example.notificationserviceproject.dto.email;

import com.example.notificationserviceproject.model.EmailStatus;

/**
 * The email provider's answer when it takes an email.
 *
 * @param status            what the provider confirmed; providers confirm acceptance, not delivery
 * @param providerMessageId the provider's id for the email
 */
public record SendResult(EmailStatus status, String providerMessageId) {
}

package com.example.notificationserviceproject.dto.email;

/**
 * A plain-text email, ready to hand to the email provider.
 *
 * @param to      the recipient's email address
 * @param subject the subject line
 * @param body    the full body text
 */
public record EmailMessage(String to, String subject, String body) {
}

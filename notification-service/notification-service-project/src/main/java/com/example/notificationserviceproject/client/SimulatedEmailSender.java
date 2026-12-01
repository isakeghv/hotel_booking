package com.example.notificationserviceproject.client;

import com.example.notificationserviceproject.dto.email.EmailMessage;
import com.example.notificationserviceproject.dto.email.SendResult;
import com.example.notificationserviceproject.model.EmailStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Stands in for a real email provider. It sends nothing, never fails and always accepts the email.
 */
@Component
public class SimulatedEmailSender implements EmailSender {

    private static final Logger log = LoggerFactory.getLogger(SimulatedEmailSender.class);

    /**
     * Logs the email instead of sending it and accepts it with a generated message id.
     *
     * @param message the email to "send"
     * @return {@link EmailStatus#ACCEPTED} with a generated message id
     */
    @Override
    public SendResult send(EmailMessage message) {
        String to = message.to();
        String subject = message.subject();
        log.info("Simulated email sent to {} with subject \"{}\"", to, subject);

        UUID messageId = UUID.randomUUID();
        String providerMessageId = messageId.toString();
        return new SendResult(EmailStatus.ACCEPTED, providerMessageId);
    }
}

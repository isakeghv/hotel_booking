package com.example.authserviceproject.service;

import com.example.authserviceproject.dto.UserRegisteredEvent;
import io.github.springwolf.bindings.kafka.annotations.KafkaAsyncOperationBinding;
import io.github.springwolf.bindings.kafka.annotations.KafkaAsyncOperationBinding.KafkaAsyncKey;
import io.github.springwolf.bindings.kafka.annotations.KafkaAsyncOperationBinding.KafkaAsyncMessageBinding;
import io.github.springwolf.core.asyncapi.annotations.AsyncOperation;
import io.github.springwolf.core.asyncapi.annotations.AsyncPublisher;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

/**
 * Service for publishing user events to Kafka.
 */
@Service
public class UserEventProducer {
    private static final String USER_REGISTERED = "user-registered";

    private final KafkaTemplate<String, UserRegisteredEvent> kafkaTemplate;

    /**
     * Creates the producer with the Kafka template used for sending.
     *
     * @param kafkaTemplate the template used to send {@link UserRegisteredEvent} messages
     */
    public UserEventProducer(KafkaTemplate<String, UserRegisteredEvent> kafkaTemplate){
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * Publishes a user registered event to the {@code user-registered} topic, using the user id as message key.
     *
     * @param event the event to publish
     */
    @AsyncPublisher(operation = @AsyncOperation(
            channelName = USER_REGISTERED,
            description = """
                    For the user-service. Sent when a new user has signed up, so the user-service creates the user's profile.

                    - Sent after the user is saved, without waiting for Kafka to store it.""",
            payloadType = UserRegisteredEvent.class))
    @KafkaAsyncOperationBinding(messageBinding = @KafkaAsyncMessageBinding(key = @KafkaAsyncKey(description = "The user id", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")))
    public void publishUserRegistered(UserRegisteredEvent event){
        kafkaTemplate.send(USER_REGISTERED, event.userId().toString(), event);
    }
}

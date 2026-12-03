package com.example.userserviceproject.service;

import com.example.userserviceproject.dto.UserRegisteredEvent;
import com.example.userserviceproject.model.User;
import com.example.userserviceproject.repository.UserRepository;
import io.github.springwolf.bindings.kafka.annotations.KafkaAsyncOperationBinding;
import io.github.springwolf.bindings.kafka.annotations.KafkaAsyncOperationBinding.KafkaAsyncKey;
import io.github.springwolf.bindings.kafka.annotations.KafkaAsyncOperationBinding.KafkaAsyncMessageBinding;
import io.github.springwolf.core.asyncapi.annotations.AsyncListener;
import io.github.springwolf.core.asyncapi.annotations.AsyncOperation;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;


/**
 * Kafka consumer that reacts to events published by the auth-service when a
 * new user registers, and creates the matching user profile in this service.
 *
 * <p>The listener is documented for Springwolf with {@link AsyncListener},
 * shown at /users/springwolf/asyncapi-ui.html.
 */
@Service
public class RegisterUserEventConsumer {

    private static final String USER_REGISTERED = "user-registered";
    private static final String USER_SERVICE_GROUP = "user-service-group";

    private final UserRepository userRepository;

    /**
     * Creates the consumer with the repository used to persist users.
     *
     * @param userRepository the repository used to save new users
     */
    public RegisterUserEventConsumer(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    /**
     * Handles a {@code user-registered} event from the auth-service by creating
     * an active {@link User} from the event data and saving it. Listens as part
     * of the {@code user-service-group} consumer group.
     *
     * @param event the registration event published by the auth-service (microservice)
     */
    @AsyncListener(operation = @AsyncOperation(
            channelName = USER_REGISTERED,
            description = """
                    Sent by the auth-service when a new user has registered. Creates the user's profile in `users`, \
                    with the same `userId` as in the auth-service, and the account active.""",
            payloadType = UserRegisteredEvent.class))
    @KafkaAsyncOperationBinding(groupId = USER_SERVICE_GROUP,
            messageBinding = @KafkaAsyncMessageBinding(key = @KafkaAsyncKey(description = "The user id", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")))
    @KafkaListener(topics = USER_REGISTERED, groupId = USER_SERVICE_GROUP)
    public void handleUserRegistered(UserRegisteredEvent event){
        User user = new User(event);
        userRepository.save(user);
    }
}

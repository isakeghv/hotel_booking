package com.example.notificationserviceproject.client;

import com.example.notificationserviceproject.dto.user.UserContactInfo;
import com.example.notificationserviceproject.dto.user.UserContactResponse;
import com.example.notificationserviceproject.exception.UserContactUnavailableException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.UUID;

/**
 * Calls the user-service's internal endpoints directly, not through the gateway.
 */
@Component
public class UserClient {

    private static final String CONTACT_PATH = "/users/{userId}/contact";

    private final RestClient userRestClient;

    /**
     * Creates the client.
     *
     * @param userRestClient the HTTP client for the user-service
     */
    public UserClient(RestClient userRestClient) {
        this.userRestClient = userRestClient;
    }

    /**
     * Fetches a user's contact info.
     *
     * @param userId the user
     * @return the user's name and email address
     * @throws UserContactUnavailableException the user doesn't exist, the call failed or the body held no email address
     */
    public UserContactInfo getContactInfo(UUID userId) {
        UserContactResponse response = fetchContact(userId);
        UserContactInfo contactInfo = response == null ? null : response.user();
        if (contactInfo == null || contactInfo.email() == null) {
            throw new UserContactUnavailableException("User-service returned no email address for user " + userId);
        }
        return contactInfo;
    }

    /**
     * Calls {@code GET /users/{userId}/contact} and turns every failure into an unchecked domain exception.
     *
     * @param userId the user
     * @return the response body, or {@code null} if it was empty
     * @throws UserContactUnavailableException the user doesn't exist, or the call failed or timed out
     */
    private UserContactResponse fetchContact(UUID userId) {
        try {
            return userRestClient.get()
                    .uri(CONTACT_PATH, userId)
                    .retrieve()
                    .body(UserContactResponse.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new UserContactUnavailableException("User " + userId + " does not exist", e);
        } catch (RestClientResponseException e) {
            int status = e.getStatusCode().value();
            throw new UserContactUnavailableException("User-service answered " + status + " for user " + userId, e);
        } catch (RestClientException e) {
            throw new UserContactUnavailableException("Could not reach user-service for user " + userId, e);
        }
    }
}

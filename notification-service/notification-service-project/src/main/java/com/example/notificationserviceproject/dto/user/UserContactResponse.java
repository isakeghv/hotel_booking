package com.example.notificationserviceproject.dto.user;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * The user-service's response body for a user's contact info.
 *
 * @param user the contact info
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record UserContactResponse(UserContactInfo user) {
}

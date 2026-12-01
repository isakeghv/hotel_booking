package com.example.notificationserviceproject.dto.user;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * A user's contact info, as returned by the user-service.
 *
 * @param firstName the user's first name
 * @param lastName  the user's last name
 * @param email     the user's email address
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record UserContactInfo(String firstName, String lastName, String email) {
}

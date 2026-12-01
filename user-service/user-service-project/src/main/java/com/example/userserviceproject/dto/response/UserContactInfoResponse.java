package com.example.userserviceproject.dto.response;

/**
 * Response record for user contact-information of single user.
 * @param firstName
 * @param lastName
 * @param email
 */
public record UserContactInfoResponse(
        String firstName,
        String lastName,
        String email
) {
}

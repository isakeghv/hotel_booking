package com.example.authserviceproject.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Summary of a single user session.
 *
 * @param sessionId the unique id of the session
 * @param current true if this is the session making the request
 * @param issuedAt the date and time the session was issued
 */
public record SessionSummary(
        @Schema(description = "The id of the session")
        UUID sessionId,
        @Schema(description = "True for the session making the request")
        boolean current,
        @Schema(description = "When the user signed in (server time)")
        LocalDateTime issuedAt) {}

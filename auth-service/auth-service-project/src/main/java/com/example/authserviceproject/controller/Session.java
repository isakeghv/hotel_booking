package com.example.authserviceproject.controller;

import com.example.authserviceproject.dto.Envelopes;
import com.example.authserviceproject.service.SessionService;
import com.example.authserviceproject.utils.ClientResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for listing a user's sessions
 */
@Tag(name = "Sessions")
@RestController
@RequestMapping("/api/auth")
public class Session {

    private final SessionService service;

    /**
     * Creates the controller with the service that provides session data.
     *
     * @param service the service used to look up sessions
     */
    public Session(SessionService service){
        this.service = service;
    }

    /**
     * Returns a summary of the sessions belonging to the authenticated user.
     * The user and session ids come from the {@code X-User-Id} and
     * {@code X-Session-Id} headers, which the gateway sets from the validated
     * access token.
     *
     * @param request   the incoming HTTP request
     * @param userId    the id of the authenticated user
     * @param sessionId the id of the caller's current session
     * @return a 200 response with the list of session summaries under the key {@code sessions}
     */
    @Operation(
            summary = "List my sessions",
            description = """
                    **Access: Signed in.**

                    The signed-in user's sessions, one per sign-in. `current` marks the session making the request.

                    **Response key:** `sessions`.
                    """)
    @ApiResponse(responseCode = "200", description = "The user's sessions")
    @GetMapping("/sessions")
    public ResponseEntity<Envelopes.SessionsResult> getSessions(
            HttpServletRequest request,
            @Parameter(hidden = true) @RequestHeader("X-user-id") String userId,
            @Parameter(hidden = true) @RequestHeader("X-session-id") String sessionId
    ){

        // NOTE : Content below should remain
        Envelopes.SessionsResult result = service.getSessions(request, userId, sessionId);
        return ClientResponse.ok(result);
    }
}

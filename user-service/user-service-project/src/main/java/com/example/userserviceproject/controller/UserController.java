package com.example.userserviceproject.controller;

import com.example.userserviceproject.dto.request.ReviewUserIdList;
import com.example.userserviceproject.dto.response.BasicUserInfoResponse;
import com.example.userserviceproject.dto.response.Envelopes;
import com.example.userserviceproject.dto.response.UserContactInfoResponse;
import com.example.userserviceproject.service.UserService;
import com.example.userserviceproject.utils.ClientResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@Tag(name = "Users")
@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService){
        this.userService = userService;
    }

    /**
     * Used to return the user-information. Only for internal use
     * @param userId UUID, id of the user
     * @return the basic user information
     */
    @Operation(
            summary = "Get a user's basic information",
            description = """
                    **Access: Internal.**

                    The user's name, id and whether the account is active.

                    **Response key:** `user`.
                    """)
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = Envelopes.BasicUserInfoResult.class)), description = "The user's basic information")
    @ApiResponse(responseCode = "400", content = @Content(), description = "The id in the path is not a valid UUID. Spring's default error body, not `err`")
    @ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "User not found")
    @ApiResponse(responseCode = "500", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The user could not be looked up")
    @GetMapping("/{userId}/basic")
    public ResponseEntity<Map<String, BasicUserInfoResponse>> getUserInfo(
            @Parameter(description = "The id of the user") @PathVariable UUID userId
    ){
        BasicUserInfoResponse userResponse = userService.getBasicUserInfo(userId);
        return ClientResponse.ok("user", userResponse);
    }

    /**
     * Used to return the contact information of a user. Only for internal use
     * @param userId UUID, id of the user
     * @return the basic user information
     */
    @Operation(
            summary = "Get a user's contact information",
            description = """
                    **Access: Internal.**

                    The user's name and email address.

                    **Response key:** `user`.
                    """)
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = Envelopes.UserContactInfoResult.class)), description = "The user's contact information")
    @ApiResponse(responseCode = "400", content = @Content(), description = "The id in the path is not a valid UUID. Spring's default error body, not `err`")
    @ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "User not found")
    @ApiResponse(responseCode = "500", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The user could not be looked up")
    @GetMapping("/{userId}/contact")
    public ResponseEntity<Map<String, UserContactInfoResponse>> getUserContactInfo(
            @Parameter(description = "The id of the user") @PathVariable UUID userId
    ){
        UserContactInfoResponse userResponse = userService.getUserContactInfo(userId);
        return ClientResponse.ok("user", userResponse);
    }

    /**
     * Used to return the user-information of several users. Only for internal use
     * @param req http request containing userIds of users to get basic information for
     * @return basic user-information of several users
     */
    @Operation(
            summary = "Get several users' basic information",
            description = """
                    **Access: Internal.**

                    The basic information of 1-30 users, by user id. A user that does not exist is not an error: \
                    it is returned with `firstName`, `lastName` and `userId` null, and `isActive` false.

                    **No response key:** the body is an object with each requested user id as a key.
                    """)
    @ApiResponse(responseCode = "200", description = "The users' basic information, by user id")
    @ApiResponse(responseCode = "400", content = @Content(schema = @Schema(oneOf = {Envelopes.ValidationErrorResult.class, Envelopes.ErrorResult.class})), description = "Invalid input. `err` lists each invalid field with a message, or is a message if an id is not a valid UUID or the body is not valid JSON")
    @PostMapping("/basic")
    public ResponseEntity<Map<UUID, BasicUserInfoResponse>> getUserInfo(@Valid @RequestBody ReviewUserIdList req){
        Map<UUID, BasicUserInfoResponse> userResponse = userService.getBasicUsersInfo(req.userIds());
        return ResponseEntity.status(200).body(userResponse);
    }
}

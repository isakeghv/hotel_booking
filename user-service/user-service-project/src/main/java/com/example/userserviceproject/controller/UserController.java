package com.example.userserviceproject.controller;

import com.example.userserviceproject.dto.request.ReviewUserIdList;
import com.example.userserviceproject.dto.response.BasicUserInfoResponse;
import com.example.userserviceproject.dto.response.Envelopes;
import com.example.userserviceproject.dto.response.StaffUserResponse;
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
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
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

    /**
     * Returns one page of the users with a lower permission level than the
     * caller, for staff. Owners see managers, employees and customers,
     * managers see employees and customers, and employees see customers.
     *
     * @param page            the page to fetch, 1-500. Each page has up to 20 users, sorted by user id
     * @param permissionLevel the caller's permission level, set by the gateway
     * @return a 200 response with the users on the page, empty if the page is past the last user
     */
    @Operation(
            summary = "List users with a lower role",
            description = """
                    **Access: Staff.**

                    One page of the users whose role is lower than the caller's: owners see managers, employees and \
                    customers, managers see employees and customers, and employees see customers. Each page has up to \
                    **20** users, sorted by user id. A page past the last user is empty, not an error.

                    **No response key:** the body is a list of users.
                    """)
    @ApiResponse(responseCode = "200", description = "The users on the page, possibly none")
    @ApiResponse(responseCode = "400", content = @Content(schema = @Schema(implementation = Envelopes.ValidationErrorResult.class)), description = "`page` is not between 1 and 500. `err` lists it with a message. A missing `page`, or one that is not a number, gives Spring's default error body, not `err`")
    @GetMapping("")
    public ResponseEntity<List<StaffUserResponse>> getUsers(
            @NotNull (message = "page must be present")
            @Min(value = 1, message = "Must be minimum 1")
            @Max(value = 500, message = "Must be max 500")
            @Parameter(description = "The page to fetch, 1-500. Each page has up to 20 users", example = "1") @RequestParam int page,
            @Parameter(hidden = true) @RequestHeader("X-Permission-Level") int permissionLevel
            ){
        List<StaffUserResponse> userResponseList = userService.getUsers(page, permissionLevel);
        return ResponseEntity.status(200).body(userResponseList);
    }

    /**
     * Searches the users with a lower role than the caller by optional filters.
     * Only staff (level 1-3) get here: access is checked by the gateway.
     *
     * @param firstName       the first name, optional
     * @param lastName        the last name, optional
     * @param phoneNumber     digits of the phone number, optional
     * @param email           the email address, optional
     * @param role            the permission level, 0-2, optional
     * @param permissionLevel the caller's permission level, from the gateway
     * @return the matching users
     */
    @Operation(
            summary = "Search users with a lower role",
            description = """
                    **Access: Staff.**

                    The users whose role is lower than the caller's that match all the filters given: owners find managers, \
                    employees and customers, managers find employees and customers, and employees find customers. \
                    At least one filter must be given. Sorted by user id.

                    - `firstName`, `lastName` and `email` must match exactly, ignoring case.
                    - `phoneNumber` matches when the stored number contains the digits given, so the country calling code \
                    can be left out. Anything but digits is ignored.
                    - An empty filter counts as not given.

                    **No response key:** the body is a list of users.
                    """)
    @ApiResponse(responseCode = "200", description = "The matching users, possibly none")
    @ApiResponse(responseCode = "400", content = @Content(schema = @Schema(oneOf = {Envelopes.ValidationErrorResult.class, Envelopes.ErrorResult.class})), description = "No filter is given (`err` is a message), or `role` is not between 0 and 2 (`err` lists it with a message). A `role` that is not a number gives Spring's default error body, not `err`")
    @ApiResponse(responseCode = "403", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "`role` is not lower than the caller's own role")
    @GetMapping("/search")
    public ResponseEntity<List<StaffUserResponse>> searchUsers(
            @Parameter(description = "The first name, exact match ignoring case", example = "Ola") @RequestParam(required = false) String firstName,
            @Parameter(description = "The last name, exact match ignoring case", example = "Nordmann") @RequestParam(required = false) String lastName,
            @Parameter(description = "Digits the phone number contains, e.g. without the country calling code", example = "91234567") @RequestParam(required = false) String phoneNumber,
            @Parameter(description = "The email address, exact match ignoring case", example = "ola.nordmann@example.com") @RequestParam(required = false) String email,
            @Min(value = 0, message = "Must be minimum 0")
            @Max(value = 2, message = "Must be max 2")
            @Parameter(description = "The permission level: 0 Customer, 1 Employee, 2 Manager. Must be lower than the caller's own", example = "0") @RequestParam(required = false) Integer role,
            @Parameter(hidden = true) @RequestHeader("X-Permission-Level") int permissionLevel
    ){
        List<StaffUserResponse> userResponseList = userService.searchUsers(firstName, lastName, phoneNumber, email, role, permissionLevel);
        return ResponseEntity.status(200).body(userResponseList);
    }
}

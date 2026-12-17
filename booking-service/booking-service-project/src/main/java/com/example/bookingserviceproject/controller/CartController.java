package com.example.bookingserviceproject.controller;

import com.example.bookingserviceproject.dto.request.ReviewAddRooms;
import com.example.bookingserviceproject.dto.request.ReviewExtraAmount;
import com.example.bookingserviceproject.dto.response.CartResponse;
import com.example.bookingserviceproject.dto.response.Envelopes;
import com.example.bookingserviceproject.service.CartService;
import com.example.bookingserviceproject.utils.ClientResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for the signed-in user's cart: the rooms the user is about
 * to book. The user is always taken from the {@code X-User-Id} header set by
 * the gateway, never from the body or path.
 */
@Tag(name = "Cart")
@RestController
@RequestMapping("/api/booking/cart")
public class CartController {
    private final CartService cartService;

    /**
     * Creates the controller with the service it delegates to.
     *
     * @param cartService service containing the cart's business logic
     */
    public CartController(CartService cartService){
        this.cartService = cartService;
    }

    /**
     * Adds rooms of one variant to the user's cart. The rooms are held by the
     * inventory-service, so no one else can book them while they are in the cart.
     *
     * @param request the validated request: variant, amount of rooms, guests and dates
     * @param userId  the id of the signed-in user, set by the gateway
     * @return a response with the whole cart after the rooms were added, the selection's id, and the extras that can be added to it
     */
    @Operation(
            summary = "Add rooms to the cart",
            description = """
                    **Access: Customer.**

                    Holds `amount` rooms of the variant for the dates in the inventory-service, and adds them to the cart. \
                    Either all rooms are held, or none. The first room creates the cart, which expires about **25 minutes** later. \
                    Adding more rooms does not extend it.

                    Each room gets an `itemId`, used to remove it or to set extras on it.

                    The rooms added by this request form a **selection**, with its own `selectionId`. `guests` is split \
                    over its rooms once, as evenly as possible and always the same way: e.g. 4 guests in 3 rooms gives \
                    1, 1 and 2. Each room shows its `guests`.

                    **Response keys:**
                    - `cart`: the whole cart after the change.
                    - `selectionId`: the selection just added, used to add an extra to all its rooms.
                    - `addons`: the extras that can be added to the selection, by category. Each is priced for one \
                    person for the stay; adding it charges that for each guest in each room.
                    """)
    @ApiResponse(responseCode = "200", description = "The rooms were added")
    @ApiResponse(responseCode = "400", content = @Content(schema = @Schema(implementation = Envelopes.ValidationErrorResult.class)), description = "Invalid input. `err` lists each invalid field with a message")
    @ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The variant does not exist or is not active")
    @ApiResponse(responseCode = "409", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The guests do not fit in the rooms, not enough rooms are available, the cart is about to expire, or the booking is being completed")
    @ApiResponse(responseCode = "500", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The cart is temporarily unavailable")
    @ApiResponse(responseCode = "503", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "Rooms cannot be reserved right now")
    @PostMapping("/rooms")
    public ResponseEntity<Envelopes.AddRoomsResult> addRooms(
            @Valid @RequestBody ReviewAddRooms request,
            @Parameter(hidden = true) @RequestHeader("X-User-Id") UUID userId
    ){
        Envelopes.AddRoomsResult result = cartService.addRooms(userId, request);
        return ClientResponse.ok(result);
    }

    /**
     * Retrieves the user's cart. A missing or expired cart is returned as an
     * empty cart, not an error.
     *
     * @param userId the id of the signed-in user, set by the gateway
     * @return a response with the cart
     */
    @Operation(
            summary = "View the cart",
            description = """
                    **Access: Customer.**

                    A missing or expired cart is returned as an empty cart (no `items`, `expiresAt` null), not as an error. \
                    The cart can be viewed while the booking is being completed.

                    **Response key:** `cart`.
                    """)
    @ApiResponse(responseCode = "200", description = "The cart, possibly empty")
    @ApiResponse(responseCode = "500", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The cart is temporarily unavailable")
    @GetMapping
    public ResponseEntity<Envelopes.CartResult> getCart(@Parameter(hidden = true) @RequestHeader("X-User-Id") UUID userId){
        CartResponse cart = cartService.getCart(userId);
        return ClientResponse.ok(new Envelopes.CartResult(cart));
    }

    /**
     * Empties the user's cart. All rooms are released in the inventory-service.
     *
     * @param userId the id of the signed-in user, set by the gateway
     * @return a 204 response without a body
     */
    @Operation(
            summary = "Empty the cart",
            description = """
                    **Access: Customer.**

                    Removes all rooms and extras, and releases the rooms in the inventory-service.

                    **No body.**
                    """)
    @ApiResponse(responseCode = "204", description = "The cart was emptied")
    @ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The cart is already empty, or has expired")
    @ApiResponse(responseCode = "409", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The booking is being completed (payment in progress), so the cart cannot be changed")
    @ApiResponse(responseCode = "500", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The cart is temporarily unavailable")
    @DeleteMapping
    public ResponseEntity<Void> emptyCart(@Parameter(hidden = true) @RequestHeader("X-User-Id") UUID userId){
        cartService.emptyCart(userId);
        return ClientResponse.noContent();
    }

    /**
     * Removes one room, and the extras on it, from the user's cart. The room
     * is released in the inventory-service, so others can book it again.
     *
     * @param itemId the id of the room in the cart
     * @param userId the id of the signed-in user, set by the gateway
     * @return a response with the whole cart after the room was removed
     */
    @Operation(
            summary = "Remove a room from the cart",
            description = """
                    **Access: Customer.**

                    Removes one room and its extras, and releases the room in the inventory-service, so others can book it.

                    **Response key:** `cart`, the whole cart after the change.
                    """)
    @ApiResponse(responseCode = "200", description = "The room was removed")
    @ApiResponse(responseCode = "400", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "An id in the path is not a valid UUID")
    @ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The room is not in the cart")
    @ApiResponse(responseCode = "409", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The booking is being completed (payment in progress), so the cart cannot be changed")
    @ApiResponse(responseCode = "500", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The cart is temporarily unavailable")
    @ApiResponse(responseCode = "503", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The room cannot be removed right now")
    @DeleteMapping("/rooms/{itemId}")
    public ResponseEntity<Envelopes.CartResult> removeRoom(
            @Parameter(description = "The id of the room in the cart (`items[].itemId`)") @PathVariable UUID itemId,
            @Parameter(hidden = true) @RequestHeader("X-User-Id") UUID userId
    ){
        CartResponse cart = cartService.removeRoom(userId, itemId);
        return ClientResponse.ok(new Envelopes.CartResult(cart));
    }

    /**
     * Sets how many of an extra a room in the user's cart has. Adds the extra
     * to the room if it does not have it yet, otherwise replaces the amount.
     *
     * @param itemId  the id of the room in the cart
     * @param extraId the id of the extra
     * @param request the validated request: how many of the extra the room should have
     * @param userId  the id of the signed-in user, set by the gateway
     * @return a response with the whole cart after the extra was set
     */
    @Operation(
            summary = "Set an extra on a room",
            description = """
                    **Access: Customer.**

                    Adds the extra to the room, or replaces its amount if the room has it already. \
                    It is priced for the room's own nights.

                    **Response key:** `cart`, the whole cart after the change.
                    """)
    @ApiResponse(responseCode = "200", description = "The extra was set")
    @ApiResponse(responseCode = "400", content = @Content(schema = @Schema(implementation = Envelopes.ValidationErrorResult.class)), description = "Invalid input. `err` lists each invalid field with a message. An invalid id in the path gives `{\"err\": \"...\"}`")
    @ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The room is not in the cart, or the extra does not exist or is not active")
    @ApiResponse(responseCode = "409", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The extra cannot be bought separately, or the booking is being completed")
    @ApiResponse(responseCode = "500", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The cart is temporarily unavailable")
    @ApiResponse(responseCode = "503", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "Extras cannot be added right now")
    @PatchMapping("/rooms/{itemId}/extras/{extraId}")
    public ResponseEntity<Envelopes.CartResult> setExtra(
            @Parameter(description = "The id of the room in the cart (`items[].itemId`)") @PathVariable UUID itemId,
            @Parameter(description = "The id of the extra in the inventory-service") @PathVariable UUID extraId,
            @Valid @RequestBody ReviewExtraAmount request,
            @Parameter(hidden = true) @RequestHeader("X-User-Id") UUID userId
    ){
        CartResponse cart = cartService.setExtra(userId, itemId, extraId, request.amount());
        return ClientResponse.ok(new Envelopes.CartResult(cart));
    }

    /**
     * Adds an extra to every room of a selection: the rooms added to the cart
     * together. Each room gets as many as it has guests.
     *
     * @param selectionId the id of the selection
     * @param extraId     the id of the extra
     * @param userId      the id of the signed-in user, set by the gateway
     * @return a response with the whole cart after the extra was added
     */
    @Operation(
            summary = "Add an extra to a selection",
            description = """
                    **Access: Customer.**

                    Adds the extra to every room of the selection, one line per room. Each room gets as many as it \
                    has `guests`, priced for its stay: the extra's price for one person × the room's guests. \
                    The price is always fetched again, so it is current. Adding it again gives the same result.

                    **No body.** **Response key:** `cart`, the whole cart after the change.
                    """)
    @ApiResponse(responseCode = "200", description = "The extra was added")
    @ApiResponse(responseCode = "400", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "An id in the path is not a valid UUID")
    @ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The selection is not in the cart, or the extra does not exist or is not active")
    @ApiResponse(responseCode = "409", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The extra cannot be bought separately, or the booking is being completed")
    @ApiResponse(responseCode = "500", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The cart is temporarily unavailable")
    @ApiResponse(responseCode = "503", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "Extras cannot be added right now")
    @PutMapping("/selections/{selectionId}/extras/{extraId}")
    public ResponseEntity<Envelopes.CartResult> addExtraToSelection(
            @Parameter(description = "The id of the selection (`selectionId`)") @PathVariable UUID selectionId,
            @Parameter(description = "The id of the extra in the inventory-service") @PathVariable UUID extraId,
            @Parameter(hidden = true) @RequestHeader("X-User-Id") UUID userId
    ){
        CartResponse cart = cartService.addExtraToSelection(userId, selectionId, extraId);
        return ClientResponse.ok(new Envelopes.CartResult(cart));
    }

    /**
     * Removes an extra from a room in the user's cart.
     *
     * @param itemId  the id of the room in the cart
     * @param extraId the id of the extra
     * @param userId  the id of the signed-in user, set by the gateway
     * @return a response with the whole cart after the extra was removed
     */
    @Operation(
            summary = "Remove an extra from a room",
            description = """
                    **Access: Customer.**

                    **Response key:** `cart`, the whole cart after the change.
                    """)
    @ApiResponse(responseCode = "200", description = "The extra was removed")
    @ApiResponse(responseCode = "400", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "An id in the path is not a valid UUID")
    @ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The room is not in the cart, or does not have this extra")
    @ApiResponse(responseCode = "409", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The booking is being completed (payment in progress), so the cart cannot be changed")
    @ApiResponse(responseCode = "500", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The cart is temporarily unavailable")
    @DeleteMapping("/rooms/{itemId}/extras/{extraId}")
    public ResponseEntity<Envelopes.CartResult> removeExtra(
            @Parameter(description = "The id of the room in the cart (`items[].itemId`)") @PathVariable UUID itemId,
            @Parameter(description = "The id of the extra in the inventory-service") @PathVariable UUID extraId,
            @Parameter(hidden = true) @RequestHeader("X-User-Id") UUID userId
    ){
        CartResponse cart = cartService.removeExtra(userId, itemId, extraId);
        return ClientResponse.ok(new Envelopes.CartResult(cart));
    }
}

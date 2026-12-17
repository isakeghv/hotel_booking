package com.example.bookingserviceproject.cache;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Access to the booking cache (Redis) for users' carts. Each cart is one hash,
 * {@code booking:cart:{userId}}, with the fields:
 * <ul>
 *     <li>{@code bookingId}: the id the booking gets when it is confirmed</li>
 *     <li>{@code expiresAt}: when the cart expires, as epoch milliseconds</li>
 *     <li>{@code item:{itemId}}: one room, as JSON</li>
 *     <li>{@code addon:{itemId}:{extraId}}: one extra on a room, as JSON</li>
 *     <li>{@code completed}: {@code "true"} while the booking is being completed (payment in progress).
 *     The cart cannot be changed then. Missing otherwise</li>
 *     <li>{@code expiryExtended}: {@code "true"} once confirm has extended the cart's expiry, which only happens once</li>
 * </ul>
 * The whole cart expires at one fixed time, set when its first room is added.
 * Adding more rooms does not extend it.
 */
@Component
public class BookingCart {
    private static final String CART_PREFIX = "booking:cart:";
    private static final String BOOKING_ID_FIELD = "bookingId";
    private static final String EXPIRES_AT_FIELD = "expiresAt";
    private static final String ITEM_FIELD_PREFIX = "item:";
    private static final String ADDON_FIELD_PREFIX = "addon:";
    private static final String COMPLETED_FIELD = "completed";
    private static final String EXPIRY_EXTENDED_FIELD = "expiryExtended";

    private final StringRedisTemplate redis;
    private final JsonMapper jsonMapper;

    /**
     * Creates the cache access with the Redis client and JSON mapper it uses.
     *
     * @param redis      client for the booking cache
     * @param jsonMapper mapper used to store cart items as JSON
     */
    public BookingCart(StringRedisTemplate redis, JsonMapper jsonMapper){
        this.redis = redis;
        this.jsonMapper = jsonMapper;
    }

    /**
     * Returns when the user's cart expires, without starting a new cart.
     *
     * @param userId the id of the user
     * @return when the cart expires, or empty if the user has no cart
     */
    public Optional<Instant> getExpiry(UUID userId){
        Object stored = redis.opsForHash().get(cartKey(userId), EXPIRES_AT_FIELD);
        return Optional.ofNullable(stored).map(value -> Instant.ofEpochMilli(Long.parseLong((String) value)));
    }

    /**
     * @param userId the id of the user
     * @return true if the user's booking is being completed, so the cart cannot be changed
     */
    public boolean isCompleted(UUID userId){
        return "true".equals(redis.opsForHash().get(cartKey(userId), COMPLETED_FIELD));
    }

    /**
     * Locks the cart while the booking is being completed: the cart cannot be
     * changed, and no other confirm can start. Only one request gets the lock,
     * also when several arrive at the same time.
     * <p>
     * If the cart expired just before, this creates a new key with only this
     * field and no expiry: the caller must read the cart again and delete it if it is gone.
     *
     * @param userId the id of the user
     * @return true if this request locked the cart, false if it was already locked
     */
    public boolean lockForCompletion(UUID userId){
        return Boolean.TRUE.equals(redis.opsForHash().putIfAbsent(cartKey(userId), COMPLETED_FIELD, "true"));
    }

    /**
     * Opens the cart again after a failed payment, so the user can change it and try again.
     *
     * @param userId the id of the user
     */
    public void unlock(UUID userId){
        redis.opsForHash().delete(cartKey(userId), COMPLETED_FIELD);
    }

    /**
     * Extends the cart's expiry, but only the first time it is called for the
     * cart: later calls change nothing. Gives the first confirm attempt time for
     * slow connections and the payment.
     *
     * @param userId the id of the user
     * @param by     how much later the cart expires
     */
    public void extendExpiryOnce(UUID userId, Duration by){
        String key = cartKey(userId);
        Boolean first = redis.opsForHash().putIfAbsent(key, EXPIRY_EXTENDED_FIELD, "true");
        if (!Boolean.TRUE.equals(first)) return;

        Object stored = redis.opsForHash().get(key, EXPIRES_AT_FIELD);
        if (stored == null) return;
        Instant extended = Instant.ofEpochMilli(Long.parseLong((String) stored)).plus(by);
        redis.opsForHash().put(key, EXPIRES_AT_FIELD, String.valueOf(extended.toEpochMilli()));
        redis.expireAt(key, extended);
    }

    /**
     * Returns when the user's cart expires. If the user has no cart, a new one
     * is started with the given expiry and a new bookingId. An existing expiry
     * or bookingId is never changed.
     *
     * @param userId    the id of the user
     * @param expiresAt the expiry to use if the cart is new
     * @return when the cart and everything in it expires
     */
    public Instant getOrStartExpiry(UUID userId, Instant expiresAt){
        String key = cartKey(userId);

        // Only the first call sets them, also when several requests arrive at the same time
        redis.opsForHash().putIfAbsent(key, BOOKING_ID_FIELD, UUID.randomUUID().toString());
        Boolean started = redis.opsForHash().putIfAbsent(key, EXPIRES_AT_FIELD, String.valueOf(expiresAt.toEpochMilli()));

        Instant cartExpiry = expiresAt;
        if (!Boolean.TRUE.equals(started)){
            Object stored = redis.opsForHash().get(key, EXPIRES_AT_FIELD);
            if (stored != null) cartExpiry = Instant.ofEpochMilli(Long.parseLong((String) stored));
        }

        // Absolute time, so setting it again does not extend it
        redis.expireAt(key, cartExpiry);
        return cartExpiry;
    }

    /**
     * Adds rooms to the user's cart. The cart must already be started with
     * {@link #getOrStartExpiry(UUID, Instant)}.
     *
     * @param userId    the id of the user
     * @param items     the rooms to add
     * @param expiresAt when the cart expires, set again so the key never ends up without an expiry
     */
    public void addItems(UUID userId, List<CartItem> items, Instant expiresAt){
        String key = cartKey(userId);
        Map<String, String> fields = new HashMap<>();
        for (CartItem item : items){
            fields.put(ITEM_FIELD_PREFIX + item.itemId(), jsonMapper.writeValueAsString(item));
        }

        redis.opsForHash().putAll(key, fields);
        redis.expireAt(key, expiresAt);
    }

    /**
     * Stores extras on rooms in the user's cart in one write, replacing the
     * line of each room that already has that extra.
     *
     * @param userId    the id of the user
     * @param addons    the extras, each on its own room
     * @param expiresAt when the cart expires, set again so a cart that expired meanwhile does not come back without an expiry
     */
    public void putAddons(UUID userId, List<CartAddon> addons, Instant expiresAt){
        String key = cartKey(userId);
        Map<String, String> fields = new HashMap<>();
        for (CartAddon addon : addons){
            fields.put(addonField(addon.itemId(), addon.extraId()), jsonMapper.writeValueAsString(addon));
        }

        redis.opsForHash().putAll(key, fields);
        redis.expireAt(key, expiresAt);
    }

    /**
     * Removes an extra from a room in the user's cart. Deleting a field that
     * no longer exists does nothing, and never creates the cart again.
     *
     * @param userId  the id of the user
     * @param itemId  the id of the room
     * @param extraId the id of the extra
     */
    public void removeAddon(UUID userId, UUID itemId, UUID extraId){
        redis.opsForHash().delete(cartKey(userId), addonField(itemId, extraId));
    }

    /**
     * Removes one room and its extras from the user's cart. When no rooms are
     * left, the whole cart is deleted, so the next room added starts a new cart.
     *
     * @param userId the id of the user
     * @param itemId the id of the room in the cart
     */
    public void removeItem(UUID userId, UUID itemId){
        String key = cartKey(userId);
        String addonPrefix = ADDON_FIELD_PREFIX + itemId + ":";

        // Redis cannot delete hash fields by pattern, so the room's extras are found by name first
        List<Object> fields = new ArrayList<>();
        fields.add(ITEM_FIELD_PREFIX + itemId);
        redis.opsForHash().keys(key).stream()
                .filter(field -> ((String) field).startsWith(addonPrefix))
                .forEach(fields::add);
        redis.opsForHash().delete(key, fields.toArray());

        // Read again after deleting, so a room added by another request in the meantime keeps its cart
        boolean hasRooms = redis.opsForHash().keys(key).stream()
                .anyMatch(field -> ((String) field).startsWith(ITEM_FIELD_PREFIX));
        if (!hasRooms) redis.delete(key);
    }

    /**
     * Deletes the user's whole cart, with its rooms and extras. The next room
     * added starts a new cart with a new bookingId.
     *
     * @param userId the id of the user
     */
    public void deleteCart(UUID userId){
        redis.delete(cartKey(userId));
    }

    /**
     * Retrieves everything in the user's cart in one request to Redis.
     *
     * @param userId the id of the user
     * @return the cart's contents, or {@link CartContents#empty()} if the user has no cart or it has expired
     */
    public CartContents getCart(UUID userId){
        Map<Object, Object> entries = redis.opsForHash().entries(cartKey(userId));
        Object bookingId = entries.get(BOOKING_ID_FIELD);
        Object expiresAt = entries.get(EXPIRES_AT_FIELD);
        if (bookingId == null || expiresAt == null) return CartContents.empty();

        Instant expiry = Instant.ofEpochMilli(Long.parseLong((String) expiresAt));
        if (!expiry.isAfter(Instant.now())) return CartContents.empty();

        List<CartItem> items = entries.entrySet().stream()
                .filter(entry -> ((String) entry.getKey()).startsWith(ITEM_FIELD_PREFIX))
                .map(entry -> jsonMapper.readValue((String) entry.getValue(), CartItem.class))
                .toList();
        Set<UUID> itemIds = items.stream().map(CartItem::itemId).collect(Collectors.toSet());
        // An extra belongs to a room: one left behind by a room removed at the same time is not part of the cart
        List<CartAddon> addons = entries.entrySet().stream()
                .filter(entry -> ((String) entry.getKey()).startsWith(ADDON_FIELD_PREFIX))
                .map(entry -> jsonMapper.readValue((String) entry.getValue(), CartAddon.class))
                .filter(addon -> itemIds.contains(addon.itemId()))
                .toList();
        boolean completed = "true".equals(entries.get(COMPLETED_FIELD));
        return new CartContents(UUID.fromString((String) bookingId), expiry, items, addons, completed);
    }

    /**
     * @param userId the id of the user
     * @return the key of the user's cart
     */
    private String cartKey(UUID userId){
        return CART_PREFIX + userId;
    }

    /**
     * @param itemId  the id of the room
     * @param extraId the id of the extra
     * @return the field of the extra on that room in the cart's hash
     */
    private String addonField(UUID itemId, UUID extraId){
        return ADDON_FIELD_PREFIX + itemId + ":" + extraId;
    }
}

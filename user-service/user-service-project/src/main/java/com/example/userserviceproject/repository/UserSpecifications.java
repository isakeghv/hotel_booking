package com.example.userserviceproject.repository;

import com.example.userserviceproject.model.User;
import org.springframework.data.jpa.domain.Specification;

/**
 * The conditions a search for users is built from. Each one is a
 * {@link Specification}, so the search only adds the conditions for the
 * filters that were given, and combines them with AND.
 */
public final class UserSpecifications {

    private UserSpecifications(){}

    /**
     * Matches users with a lower permission level than the given one.
     *
     * @param permissionLevel the level the users must be below
     * @return the condition
     */
    public static Specification<User> permissionLevelBelow(int permissionLevel){
        return (root, query, cb) -> cb.lessThan(root.get("permissionLevel"), permissionLevel);
    }

    /**
     * Matches users with exactly the given permission level.
     *
     * @param permissionLevel the level the users must have
     * @return the condition
     */
    public static Specification<User> permissionLevelIs(int permissionLevel){
        return (root, query, cb) -> cb.equal(root.get("permissionLevel"), permissionLevel);
    }

    /**
     * Matches users whose text field equals the given value, ignoring case.
     *
     * @param field the name of the field on {@link User}, e.g. firstName
     * @param value the value the field must equal
     * @return the condition
     */
    public static Specification<User> equalsIgnoreCase(String field, String value){
        String lowerValue = value.toLowerCase();
        return (root, query, cb) -> cb.equal(cb.lower(root.get(field)), lowerValue);
    }

    /**
     * Matches users whose phone number contains the given digits, so the
     * country calling code can be left out.
     *
     * @param digits the digits the phone number must contain. Only digits, so no LIKE wildcards
     * @return the condition
     */
    public static Specification<User> phoneNumberContains(String digits){
        String pattern = "%" + digits + "%";
        return (root, query, cb) -> cb.like(root.get("phoneNumber"), pattern);
    }
}

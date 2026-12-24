package com.example.userserviceproject.repository;

import com.example.userserviceproject.model.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for {@link User} entities, keyed by the user's {@link UUID}.
 * Searches with optional filters use {@link UserSpecifications}.
 */
public interface UserRepository extends JpaRepository<User, UUID>, JpaSpecificationExecutor<User> {

    /**
     * Finds a user by their user id.
     *
     * @param userId the id of the user to look up
     * @return an {@link Optional} containing the user, or empty if no user has
     *         the given id
     */
    Optional<User> findByUserId(UUID userId);

    /**
     * To find several users by userId
     *
     * @param userIds the id's of the user to find
     * @return a {@link List} containing the found users
     */
    List<User> findAllByUserIdIn(List<UUID> userIds);

    /**
     * To find several users with a permissionLevel less than the permissionLevel of the current user
     * @param permissionLevel int, permission-level of current user
     * @param pageable Pageable, enabling pagination
     * @return a {@link List} containing the found users
     */
    List<User> findAllByPermissionLevelIsLessThan(int permissionLevel, Pageable pageable);
}

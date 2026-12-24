package com.example.userserviceproject.service;

import com.example.userserviceproject.dto.response.BasicUserInfoResponse;
import com.example.userserviceproject.dto.response.StaffUserResponse;
import com.example.userserviceproject.dto.response.UserContactInfoResponse;
import com.example.userserviceproject.exception.BadRequestException;
import com.example.userserviceproject.exception.InternalServerException;
import com.example.userserviceproject.exception.NotFoundException;
import com.example.userserviceproject.exception.UnauthorizedException;
import com.example.userserviceproject.mapper.BasicUserInfoResponseMapper;

import java.util.stream.Collectors;

import com.example.userserviceproject.mapper.StaffUserResponseMapper;
import com.example.userserviceproject.mapper.UserContactInfoResponseMapper;
import com.example.userserviceproject.model.User;
import com.example.userserviceproject.repository.UserRepository;
import com.example.userserviceproject.repository.UserSpecifications;
import com.example.userserviceproject.utils.FilterUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final BasicUserInfoResponseMapper basicUserInfoResponseMapper;
    private final UserContactInfoResponseMapper userContactInfoResponseMapper;
    private final StaffUserResponseMapper staffUserResponseMapper;

    public UserService(
            UserRepository userRepository,
            BasicUserInfoResponseMapper basicUserInfoResponseMapper,
            UserContactInfoResponseMapper userContactInfoResponseMapper,
            StaffUserResponseMapper staffUserResponseMapper

    ){
        this.userRepository = userRepository;
        this.basicUserInfoResponseMapper = basicUserInfoResponseMapper;
        this.userContactInfoResponseMapper = userContactInfoResponseMapper;
        this.staffUserResponseMapper = staffUserResponseMapper;
    }

    /**
     * To get basic user information of a user
     * @param userId UUID, id of user to find
     * @return BasicR
     */
    public BasicUserInfoResponse getBasicUserInfo(UUID userId){
        User user;
        try {
            Optional<User> optUser = userRepository.findByUserId(userId);
            if (optUser.isEmpty()) throw new NotFoundException("user not found");
            user = optUser.get();
        } catch (DataAccessException e){
            throw new InternalServerException("Internal server error");
        }

        return basicUserInfoResponseMapper.toResponse(user);
    }

    /**
     * To get user contact-information of a user
     * @param userId UUID, id of user to find
     * @return BasicR
     */
    public UserContactInfoResponse getUserContactInfo(UUID userId){
        User user;
        try {
            Optional<User> optUser = userRepository.findByUserId(userId);
            if (optUser.isEmpty()) throw new NotFoundException("user not found");
            user = optUser.get();
        } catch (DataAccessException e){
            throw new InternalServerException("Internal server error");
        }

        return userContactInfoResponseMapper.toResponse(user);
    }

    /**
     * To get basic information for several users by userId.
     * <p>
     *     Does not throw any errs. If a user is not found, it instead sets it as an empty user.
     *     method is mainly intended to be used for docker-internal calls,
     *     where throwing err can cause unwanted issues; no users being returned at all due to few missing
     * </p>
     * @param userIds UUID, list of user-ids for users to find
     * @return a map of basic user-info by userId
     */
    public Map<UUID, BasicUserInfoResponse> getBasicUsersInfo(List<UUID> userIds){
        List<User> users = userRepository.findAllByUserIdIn(userIds);

        // Maps by filtering out single user from list using userId
        // If user is not found in list of users, an empty user is created.
        return  userIds.stream().collect(Collectors.toMap(
                userId -> userId,
                userId -> {
                    User user = users
                            .stream()
                            .filter(
                                    usr -> usr.getUserId().equals(userId)
                            ).findFirst()
                            .orElse(new User());
                    return basicUserInfoResponseMapper.toResponse(user);
                }
        ));
    }

    /**
     * Finds one page of the users with a lower permission level than the caller,
     * so staff only see users below their own role.
     *
     * @param page            the page to fetch, starting at 1. Each page has up to 20 users, sorted by user id
     * @param permissionLevel the caller's permission level. Only users with a lower level are returned
     * @return the users on the page, empty if the page is past the last user
     */
    public List<StaffUserResponse> getUsers(int page, int permissionLevel){
        int returnedAmount = 20;
        int offset = Math.max(page, 1) - 1;
        Pageable pageable = PageRequest.of(offset, returnedAmount, Sort.by("userId"));
        List<User> users = userRepository.findAllByPermissionLevelIsLessThan(permissionLevel, pageable);
        return users.stream().map(staffUserResponseMapper::toResponse).toList();

    }

    /**
     * Searches the users with a lower permission level than the caller. Only
     * the filters that are given are used, and a user must match all of them.
     * Names and email must match exactly, ignoring case. The phone number must
     * contain the digits given, so the country calling code can be left out.
     *
     * @param firstName       the first name, or null
     * @param lastName        the last name, or null
     * @param phoneNumber     digits of the phone number, or null. Anything but digits is ignored
     * @param email           the email address, or null
     * @param role            the permission level, 0-2, or null
     * @param permissionLevel the caller's permission level. Only users with a lower level are returned
     * @return the matching users, sorted by user id, possibly none
     * @throws BadRequestException   if no filter is given
     * @throws UnauthorizedException if the role is not below the caller's own level
     */
    public List<StaffUserResponse> searchUsers(String firstName, String lastName, String phoneNumber,
                                               String email, Integer role, int permissionLevel){
        String firstNameFilter = FilterUtils.blankToNull(firstName);
        String lastNameFilter = FilterUtils.blankToNull(lastName);
        String emailFilter = FilterUtils.blankToNull(email);
        String phoneNumberDigitsOnly = phoneNumber == null ? null : phoneNumber.replaceAll("\\D", "");
        String phoneDigits = FilterUtils.blankToNull(phoneNumberDigitsOnly);

        if (firstNameFilter == null && lastNameFilter == null && emailFilter == null && phoneDigits == null && role == null){
            throw new BadRequestException("At least one filter must be given");
        }
        if (role != null && role >= permissionLevel){
            throw new UnauthorizedException("Not allowed to search for users with this role");
        }

        Specification<User> spec = UserSpecifications.permissionLevelBelow(permissionLevel);
        if (firstNameFilter != null) spec = spec.and(UserSpecifications.equalsIgnoreCase("firstName", firstNameFilter));
        if (lastNameFilter != null) spec = spec.and(UserSpecifications.equalsIgnoreCase("lastName", lastNameFilter));
        if (emailFilter != null) spec = spec.and(UserSpecifications.equalsIgnoreCase("email", emailFilter));
        if (phoneDigits != null) spec = spec.and(UserSpecifications.phoneNumberContains(phoneDigits));
        if (role != null) spec = spec.and(UserSpecifications.permissionLevelIs(role));

        Sort sort = Sort.by("userId");
        List<User> users = userRepository.findAll(spec, sort);
        return users.stream().map(staffUserResponseMapper::toResponse).toList();
    }
}

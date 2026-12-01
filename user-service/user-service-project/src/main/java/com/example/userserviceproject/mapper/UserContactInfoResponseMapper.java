package com.example.userserviceproject.mapper;
import com.example.userserviceproject.dto.response.UserContactInfoResponse;

import com.example.userserviceproject.model.User;
import org.springframework.stereotype.Component;

/**
 * Mapper for turning user-object into response object for contact-information
 */
@Component
public class UserContactInfoResponseMapper {

    /**
     * turning user-object into basic user response object
     * @param user user-object to turn into response-object
     * @return BasicUserInfoResponse of user.
     */
    public UserContactInfoResponse toResponse(User user){
        return new UserContactInfoResponse(
                user.getFirstName(),
                user.getLastName(),
                user.getEmail()
        );
    }
}

package com.example.userserviceproject.mapper;

import com.example.userserviceproject.dto.response.StaffUserResponse;
import com.example.userserviceproject.model.User;
import org.springframework.stereotype.Component;


/**
 * Mapper for turning user-object into staff-response object
 */
@Component
public class StaffUserResponseMapper {

    /**
     * Turns a permission level into the name of the role.
     *
     * @param level the permission level, 0-3
     * @return Customer (0), Employee (1), Manager (2) or Owner (3)
     */
    private String getRole(int level){
        if (level == 0) return "Customer";
        if (level == 1) return "Employee";
        if (level == 2) return "Manager";
        return "Owner";
    }

    /**
     * Turns a user into the response shown to staff in the list of users.
     *
     * @param user the user to turn into a response
     * @return the user's name, id, role and whether the account is active
     */
    public StaffUserResponse toResponse(User user){

        String role = getRole(user.getPermissionLevel());

        return new StaffUserResponse(
                user.getFirstName(),
                user.getLastName(),
                user.getUserId(),
                role,
                user.getIsActive()
        );
    }
}

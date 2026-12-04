package com.example.dbseeding.data.authData;

import com.example.dbseeding.models.authModels.UserCredentials;
import com.example.dbseeding.models.userModels.User;

import java.util.UUID;

public enum CredentialsData {
    DANIELLA("daniella@employee.com", "PAss12!!",   1, true),
    DAVE    ("dave@manager.com",     "PAss12!!",   2, true),
    JANE    ("jane@owner.com",     "PAss12!!", 3, true),

    //Only a customer can have a booking
    JOHN    ("john@customer.com",     "PAss12!!", 0, true),
    MARTIN    ("martin@customer.com",     "PAss12!!", 0, true),
    SANDRA    ("sandra@customer.com",     "PAss12!!", 0, true),
    WILL    ("will@customer.com",     "PAss12!!", 0, true),
    ERIKA    ("erika@customer.com",     "PAss12!!", 0, true),
    CHRIS    ("chris@customer.com",     "PAss12!!", 0, true),
    LISA    ("lisa@customer.com",     "PAss12!!", 0, true);

    private final String email, password;
    private final int permissionLevel;
    private final boolean isActive;

    CredentialsData(String email, String password, int permissionLevel, boolean isActive ) {
        this.email = email;
        this.password = password;
        this.permissionLevel = permissionLevel;
        this.isActive = isActive;
    }
    public UserCredentials get() {
        UUID userId = UUID.randomUUID();
        return new UserCredentials(userId, email, password, permissionLevel, isActive);
    }
}

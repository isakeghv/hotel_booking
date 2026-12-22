package com.example.dbseeding.data.userData;

import com.example.dbseeding.models.authModels.UserCredentials;
import com.example.dbseeding.models.userModels.User;

import java.util.UUID;

public enum UserData {
    //Working at hotel
    DANIELLA("Daniella", "Doe",   "+4500000000"),
    DAVE    ("Dave", "Joe",   "+4500000001"),
    JANE    ("Jane",     "Smith", "+4500000002"),

    //customers
    JOHN    ("John",     "Smith", "+4500000004"),
    MARTIN    ("martin",   "Doe",  "+4500000005"),
    SANDRA    ("sandra",   "Doe",  "+4500000006"),
    WILL    ("will",  "Doe",   "+4500000007"),
    ERIKA    ("erika",   "Doe",  "+4500000008"),
    CHRIS    ("chris",  "Doe",   "+4500000009"),
    LISA    ("lisa",   "Doe",  "+4500000010");

    private final String firstName, lastName, phone;

    UserData(String firstName, String lastName, String phone) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
    }
    public User with(UserCredentials creds) {
        return new User(creds.userId(), creds.email(), firstName, lastName, phone, creds.permissionLevel(), true);
    }
}

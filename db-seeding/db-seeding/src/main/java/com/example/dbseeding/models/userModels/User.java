package com.example.dbseeding.models.userModels;

import java.util.UUID;

public record User(
        UUID userId,
        String email,
        String firstName,
        String lastName,
        String phoneNumber,
        int permissionLevel,
        boolean isActive
) {}

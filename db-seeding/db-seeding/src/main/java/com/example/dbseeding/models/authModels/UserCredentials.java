package com.example.dbseeding.models.authModels;

import java.util.UUID;

public record UserCredentials(
        UUID userId,
        String email,
        String password,
        int permissionLevel,
        boolean isActive
) {
}

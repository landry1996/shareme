package net.landry.sharemebackend.user.dto;

import net.landry.sharemebackend.user.domain.enums.AccountType;
import net.landry.sharemebackend.user.domain.enums.Role;

import java.time.LocalDateTime;
import java.util.UUID;

public record UserDto(
        UUID id,
        String displayName,
        String username,
        String firstName,
        String lastName,
        String email,
        AccountType accountType,
        Role role,
        String avatarUrl,
        UUID defaultProfileId,
        String preferredLanguage,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}

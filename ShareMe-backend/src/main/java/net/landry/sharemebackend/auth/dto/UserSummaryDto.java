package net.landry.sharemebackend.auth.dto;

import net.landry.sharemebackend.user.domain.enums.AccountType;

import java.util.UUID;

public record UserSummaryDto(
        UUID id,
        String email,
        String username,
        String firstName,
        String lastName,
        AccountType accountType,
        String avatarUrl
) {}

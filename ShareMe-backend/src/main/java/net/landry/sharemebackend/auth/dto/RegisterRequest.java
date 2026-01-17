package net.landry.sharemebackend.auth.dto;

import net.landry.sharemebackend.user.domain.enums.AccountType;

public record RegisterRequest(
        String email,
        String username,
        String password,
        String firstName,
        String lastName,
        AccountType requestedAccountType
) {}

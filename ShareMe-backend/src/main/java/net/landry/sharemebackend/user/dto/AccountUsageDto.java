package net.landry.sharemebackend.user.dto;

import net.landry.sharemebackend.user.domain.enums.AccountType;

import java.util.UUID;

public record AccountUsageDto(
        UUID userId,
        AccountType accountType,

        ResourceUsageDto profiles,
        ResourceUsageDto devices,
        ResourceUsageDto shareTokens
) {}

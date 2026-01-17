package net.landry.sharemebackend.user.dto;

import jakarta.validation.constraints.NotNull;
import net.landry.sharemebackend.user.domain.enums.AccountType;

public record UpgradeAccountRequest(
        @NotNull
        AccountType targetType
) {}

package net.landry.sharemebackend.auth.dto;


import net.landry.sharemebackend.user.dto.AccountPlanDto;
import net.landry.sharemebackend.user.dto.AccountUsageDto;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresInSeconds,
        UserSummaryDto user,
        AccountPlanDto plan,
        AccountUsageDto usage
) {}

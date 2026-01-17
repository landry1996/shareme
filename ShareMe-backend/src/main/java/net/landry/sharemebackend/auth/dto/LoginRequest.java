package net.landry.sharemebackend.auth.dto;

public record LoginRequest(
        String emailOrUsername,
        String password,
        String deviceId,
        String deviceType,
        String platform,
        String appVersion,
        String pushToken
) {}

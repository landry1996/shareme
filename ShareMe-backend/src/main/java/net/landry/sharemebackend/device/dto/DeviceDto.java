package net.landry.sharemebackend.device.dto;

import net.landry.sharemebackend.device.domain.enums.DevicePlatform;
import net.landry.sharemebackend.device.domain.enums.DeviceType;

import java.time.LocalDateTime;
import java.util.UUID;

public record DeviceDto(
        UUID id,
        UUID userId,
        String deviceId,
        DeviceType deviceType,
        DevicePlatform platform,
        String model,
        String osVersion,
        String appVersion,
        boolean supportsBluetooth,
        boolean supportsNfc,
        boolean supportsUwb,
        String pushToken,
        boolean active,
        String label,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        LocalDateTime lastSeenAt
) {}


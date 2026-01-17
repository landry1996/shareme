package net.landry.sharemebackend.audit.dto;

import net.landry.sharemebackend.device.domain.enums.DevicePlatform;
import net.landry.sharemebackend.device.domain.enums.DeviceType;

import java.time.LocalDateTime;
import java.util.UUID;

public record ScanEventDto(
        UUID id,
        UUID ownerUserId,
        UUID shareTokenId,
        UUID scannerUserId,
        String scannerDeviceId,
        DeviceType scannerDeviceType,
        DevicePlatform scannerPlatform,
        String scannerAppVersion,
        String scannerLanguage,
        Double latitude,
        Double longitude,
        LocalDateTime scannedAt
) {}

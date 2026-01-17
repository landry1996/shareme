package net.landry.sharemebackend.audit.dto;

import net.landry.sharemebackend.device.domain.enums.DevicePlatform;
import net.landry.sharemebackend.device.domain.enums.DeviceType;

import java.time.LocalDateTime;

public record ScanDeviceStatsDto(
        String scannerDeviceId,
        DeviceType scannerDeviceType,
        DevicePlatform scannerPlatform,
        String lastAppVersion,
        long totalScans,
        LocalDateTime firstScanAt,
        LocalDateTime lastScanAt
) {}

package net.landry.sharemebackend.device.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import net.landry.sharemebackend.device.domain.enums.DevicePlatform;
import net.landry.sharemebackend.device.domain.enums.DeviceType;

public record DeviceRegisterRequest(
        @NotBlank
        String deviceId,

        @NotNull
        DeviceType deviceType,

        @NotNull
        DevicePlatform platform,

        String model,
        String osVersion,
        String appVersion,

        Boolean supportsBluetooth,
        Boolean supportsNfc,
        Boolean supportsUwb,

        String pushToken,

        String label
) {}

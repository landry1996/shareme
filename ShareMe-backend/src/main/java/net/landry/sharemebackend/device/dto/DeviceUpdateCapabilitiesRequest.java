package net.landry.sharemebackend.device.dto;

public record DeviceUpdateCapabilitiesRequest(
        Boolean supportsBluetooth,
        Boolean supportsNfc,
        Boolean supportsUwb,
        String pushToken,
        String appVersion,
        String label
) {}


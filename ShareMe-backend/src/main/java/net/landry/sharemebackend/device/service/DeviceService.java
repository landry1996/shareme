package net.landry.sharemebackend.device.service;

import net.landry.sharemebackend.device.dto.DeviceDto;
import net.landry.sharemebackend.device.dto.DeviceRegisterRequest;
import net.landry.sharemebackend.device.dto.DeviceUpdateCapabilitiesRequest;

import java.util.List;
import java.util.UUID;

public interface DeviceService {

    DeviceDto registerOrUpdateDevice(UUID userId, DeviceRegisterRequest request);

    List<DeviceDto> getActiveDevicesForUser(UUID userId);

    void deactivateDevice(UUID userId, String deviceId);

    DeviceDto updateCapabilities(UUID userId, String deviceId, DeviceUpdateCapabilitiesRequest request);
}

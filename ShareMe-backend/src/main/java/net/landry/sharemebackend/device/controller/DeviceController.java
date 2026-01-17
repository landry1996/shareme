package net.landry.sharemebackend.device.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.landry.sharemebackend.auth.annotations.IsOwner;
import net.landry.sharemebackend.device.dto.DeviceDto;
import net.landry.sharemebackend.device.dto.DeviceRegisterRequest;
import net.landry.sharemebackend.device.dto.DeviceUpdateCapabilitiesRequest;
import net.landry.sharemebackend.device.service.DeviceService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/devices")
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceService deviceService;

    @IsOwner
    @PostMapping("/users/{userId}/register")
    @ResponseStatus(HttpStatus.CREATED)
    public DeviceDto registerOrUpdateDevice(
            @PathVariable UUID userId,
            @Valid @RequestBody DeviceRegisterRequest request
    ) {
        return deviceService.registerOrUpdateDevice(userId, request);
    }

    @IsOwner
    @GetMapping("/users/{userId}")
    public List<DeviceDto> getActiveDevices(@PathVariable UUID userId) {
        return deviceService.getActiveDevicesForUser(userId);
    }

    @IsOwner
    @PostMapping("/users/{userId}/{deviceId}/deactivate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivateDevice(
            @PathVariable UUID userId,
            @PathVariable String deviceId
    ) {
        deviceService.deactivateDevice(userId, deviceId);
    }

    @IsOwner
    @PatchMapping("/users/{userId}/{deviceId}")
    public DeviceDto updateCapabilities(
            @PathVariable UUID userId,
            @PathVariable String deviceId,
            @Valid @RequestBody DeviceUpdateCapabilitiesRequest request
    ) {
        return deviceService.updateCapabilities(userId, deviceId, request);
    }
}

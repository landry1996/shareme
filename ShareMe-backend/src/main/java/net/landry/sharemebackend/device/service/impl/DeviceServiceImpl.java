package net.landry.sharemebackend.device.service.impl;

import lombok.RequiredArgsConstructor;
import net.landry.sharemebackend.common.exception.ResourceLimitExceededException;
import net.landry.sharemebackend.common.exception.ResourceNotFoundException;
import net.landry.sharemebackend.device.domain.entity.Device;
import net.landry.sharemebackend.device.dto.DeviceDto;
import net.landry.sharemebackend.device.dto.DeviceRegisterRequest;
import net.landry.sharemebackend.device.dto.DeviceUpdateCapabilitiesRequest;
import net.landry.sharemebackend.device.repository.DeviceRepository;
import net.landry.sharemebackend.device.service.DeviceService;
import net.landry.sharemebackend.user.domain.AccountLimits;
import net.landry.sharemebackend.user.domain.entity.User;
import net.landry.sharemebackend.user.domain.enums.AccountType;
import net.landry.sharemebackend.user.repository.UserRepository;
import net.landry.sharemebackend.user.service.AccountLimitsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DeviceServiceImpl implements DeviceService {

    private final DeviceRepository deviceRepository;
    private final UserRepository userRepository;
    private final AccountLimitsService accountLimitsService;

    @Override
    @Transactional
    public DeviceDto registerOrUpdateDevice(UUID userId, DeviceRegisterRequest request) {
        User user = getUserOrThrow(userId);

        Device device = deviceRepository.findByUserIdAndDeviceId(userId, request.deviceId())
                .orElseGet(() -> createNewDevice(user, request.deviceId()));

        boolean isNew = device.getId() == null;
        boolean wasInactive = !device.isActive();

        // Si on active un nouveau device ou un ancien qui était inactif → vérifier la limite FREE/PRO
        if (isNew || wasInactive) {
            enforceDeviceLimit(user);
        }

        applyRegisterData(device, request);
        Device saved = deviceRepository.save(device);

        return toDto(saved);
    }

    @Override
    public List<DeviceDto> getActiveDevicesForUser(UUID userId) {
        return deviceRepository.findByUserIdAndActiveTrue(userId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public void deactivateDevice(UUID userId, String deviceId) {
        Device device = getDeviceOrThrow(userId, deviceId);
        device.setActive(false);
        deviceRepository.save(device);
    }

    @Override
    @Transactional
    public DeviceDto updateCapabilities(UUID userId, String deviceId, DeviceUpdateCapabilitiesRequest request) {
        Device device = getDeviceOrThrow(userId, deviceId);

        applyCapabilitiesUpdate(device, request);
        device.setLastSeenAt(LocalDateTime.now());

        Device saved = deviceRepository.save(device);
        return toDto(saved);
    }

    // -------------------------------------------------------------------------
    // Helpers métier
    // -------------------------------------------------------------------------

    private User getUserOrThrow(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private Device getDeviceOrThrow(UUID userId, String deviceId) {
        return deviceRepository.findByUserIdAndDeviceId(userId, deviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Device not found for this user"));
    }

    private Device createNewDevice(User user, String deviceId) {
        return Device.builder()
                .userId(user.getId())
                .deviceId(deviceId)
                .active(false)
                .build();
    }

    private void applyRegisterData(Device device, DeviceRegisterRequest request) {
        device.setDeviceType(request.deviceType());
        device.setPlatform(request.platform());
        device.setModel(request.model());
        device.setOsVersion(request.osVersion());
        device.setAppVersion(request.appVersion());
        device.setPushToken(request.pushToken());

        device.setSupportsBluetooth(evaluateBoolean(request.supportsBluetooth(), false));
        device.setSupportsNfc(evaluateBoolean(request.supportsNfc(), false));
        device.setSupportsUwb(evaluateBoolean(request.supportsUwb(), false));

        device.setActive(true);
        device.setLastSeenAt(LocalDateTime.now());

        handleLabel(device, request.label());
    }

    private void applyCapabilitiesUpdate(Device device, DeviceUpdateCapabilitiesRequest request) {
        updateIfNotNull(request.supportsBluetooth(), device::setSupportsBluetooth);
        updateIfNotNull(request.supportsNfc(), device::setSupportsNfc);
        updateIfNotNull(request.supportsUwb(), device::setSupportsUwb);
        updateIfNotNull(request.pushToken(), device::setPushToken);
        updateIfNotNull(request.appVersion(), device::setAppVersion);

        if (request.label() != null) {
            handleLabel(device, request.label());
        }
    }

    /**
     * Boolean nullable → valeur par défaut si null.
     */
    private boolean evaluateBoolean(Boolean value, boolean defaultValue) {
        return value != null ? value : defaultValue;
    }

    /**
     * Met à jour un champ uniquement si la valeur n'est pas nulle.
     */
    private <T> void updateIfNotNull(T value, Consumer<T> setter) {
        if (value != null) {
            setter.accept(value);
        }
    }

    /**
     * Gestion centralisée du label :
     * - null → on ne touche pas
     * - vide → null (laisser l’entity générer un label par défaut si tu as une logique)
     * - non vide → trim + set
     */
    private void handleLabel(Device device, String requestedLabel) {
        if (requestedLabel == null) {
            return;
        }
        String trimmed = requestedLabel.trim();
        device.setLabel(trimmed.isEmpty() ? null : trimmed);
    }

    /**
     * Règle business FREE / PRO :
     * - FREE → 1 device actif max
     * - PRO  → 3 devices actifs max
     */
    private void enforceDeviceLimit(User user) {
        long activeDevices = deviceRepository.countByUserIdAndActiveTrue(user.getId());
        AccountLimits limits = accountLimitsService.getLimits(user.getAccountType());

        if (activeDevices >= limits.maxDevices()) {
            throw new ResourceLimitExceededException(
                    "You reached the maximum number of active devices for your plan. " +
                            "Current: %d, Max allowed: %d. Please deactivate another device or upgrade your plan."
                                    .formatted(activeDevices, limits.maxDevices())
            );
        }
    }

    private ResourceLimitExceededException createLimitException(AccountType accountType, long activeDevices) {
        return switch (accountType) {
            case FREE -> new ResourceLimitExceededException(
                    "Free accounts are limited to 1 active device (you have %d). Please deactivate another device or upgrade to PRO."
                            .formatted(activeDevices)
            );
            case PRO -> new ResourceLimitExceededException(
                    "PRO accounts are limited to 3 active devices (you have %d). Please deactivate another device before activating a new one."
                            .formatted(activeDevices)
            );
            default -> new ResourceLimitExceededException(
                    "Device limit exceeded for account type %s (you have %d active devices)."
                            .formatted(accountType, activeDevices)
            );
        };
    }

    private DeviceDto toDto(Device d) {
        return new DeviceDto(
                d.getId(),
                d.getUserId(),
                d.getDeviceId(),
                d.getDeviceType(),
                d.getPlatform(),
                d.getModel(),
                d.getOsVersion(),
                d.getAppVersion(),
                d.isSupportsBluetooth(),
                d.isSupportsNfc(),
                d.isSupportsUwb(),
                d.getPushToken(),
                d.isActive(),
                d.getLabel(),
                d.getCreatedAt(),
                d.getUpdatedAt(),
                d.getLastSeenAt()
        );
    }
}

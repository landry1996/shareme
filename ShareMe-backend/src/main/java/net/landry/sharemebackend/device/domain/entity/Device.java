package net.landry.sharemebackend.device.domain.entity;

import net.landry.sharemebackend.device.domain.enums.DevicePlatform;
import net.landry.sharemebackend.device.domain.enums.DeviceType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "devices",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_device_user_deviceid", columnNames = {"user_id", "device_id"})
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Device {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "device_id", nullable = false, length = 128)
    private String deviceId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DeviceType deviceType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DevicePlatform platform;

    @Column(length = 160)
    private String model;

    @Column(length = 60)
    private String osVersion;

    @Column(length = 40)
    private String appVersion;

    // 🔹 NOUVEAU : label humain, modifiable par l'utilisateur
    @Column(length = 80)
    private String label;

    @Column(nullable = false)
    private boolean supportsBluetooth;

    @Column(nullable = false)
    private boolean supportsNfc;

    @Column(nullable = false)
    private boolean supportsUwb;

    @Column(length = 512)
    private String pushToken;

    @Column(nullable = false)
    private boolean active;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Column
    private LocalDateTime lastSeenAt;

    @PrePersist
    void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
        lastSeenAt = createdAt;
        if (!active) {
            active = true;
        }
        if (label == null || label.isBlank()) {
            label = defaultLabel();
        }
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = LocalDateTime.now();
        if (label == null || label.isBlank()) {
            label = defaultLabel();
        }
    }

    private String defaultLabel() {
        return switch (platform) {
            case ANDROID -> "Téléphone Android";
            case IOS -> "iPhone";
            default -> "Appareil " + deviceType.name().toLowerCase();
        };
    }
}

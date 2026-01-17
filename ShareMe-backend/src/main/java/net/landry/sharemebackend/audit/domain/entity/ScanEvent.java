package net.landry.sharemebackend.audit.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import net.landry.sharemebackend.device.domain.enums.DevicePlatform;
import net.landry.sharemebackend.device.domain.enums.DeviceType;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "scan_events",
        indexes = {
                @Index(name = "idx_scan_owner", columnList = "ownerUserId"),
                @Index(name = "idx_scan_token", columnList = "shareTokenId"),
                @Index(name = "idx_scan_date", columnList = "scannedAt"),
                @Index(name = "idx_scan_ip", columnList = "ipAddress"),
                @Index(name = "idx_scan_fingerprint", columnList = "deviceFingerprint")
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScanEvent {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private UUID ownerUserId;      // propriétaire du token

    @Column(nullable = false)
    private UUID shareTokenId;

    @Column
    private UUID scannerUserId;    // si utilisateur loggé, sinon null

    @Column(length = 128)
    private String scannerDeviceId;   // deviceId venant du mobile

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private DeviceType scannerDeviceType;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private DevicePlatform scannerPlatform;

    @Column(length = 60)
    private String scannerAppVersion;

    @Column(length = 10)
    private String scannerLanguage;

    @Column
    private Double latitude;

    @Column
    private Double longitude;

    // Champs enrichis pour la traçabilité avancée
    @Column(length = 512)
    private String userAgent;

    @Column(length = 45)  // IPv6 max length
    private String ipAddress;

    @Column(length = 128)
    private String deviceFingerprint;

    @Column(length = 64)
    private String timezone;

    @Column(length = 20)
    private String screenResolution;

    @Column(length = 100)
    private String country;

    @Column(length = 100)
    private String city;

    @Column(length = 20)
    private String isp;

    @Column
    private Boolean signatureValid;  // Signature HMAC validée

    @Column
    private Boolean suspiciousActivity;  // Activité suspecte détectée

    @Column(length = 255)
    private String suspiciousReason;  // Raison si suspicieux

    @Column(nullable = false)
    private LocalDateTime scannedAt;

    @PrePersist
    void prePersist() {
        if (scannedAt == null) {
            scannedAt = LocalDateTime.now();
        }
    }
}

package net.landry.sharemebackend.share.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import net.landry.sharemebackend.device.domain.enums.DevicePlatform;
import net.landry.sharemebackend.device.domain.enums.DeviceType;

/**
 * Requête enrichie pour le scan d'un QR code avec traçabilité complète.
 *
 * @param signature       Signature HMAC du token (optionnel, pour validation)
 * @param deviceId        Identifiant unique de l'appareil
 * @param deviceType      Type d'appareil (SMARTPHONE, TABLET, etc.)
 * @param platform        Plateforme (ANDROID, IOS)
 * @param appVersion      Version de l'application mobile
 * @param language        Langue préférée de l'utilisateur
 * @param latitude        Latitude GPS (optionnel)
 * @param longitude       Longitude GPS (optionnel)
 * @param userAgent       User-Agent du navigateur/app
 * @param ipAddress       Adresse IP (sera extraite côté serveur si non fournie)
 * @param deviceFingerprint Empreinte unique de l'appareil pour anti-fraude
 * @param timezone        Fuseau horaire de l'appareil
 * @param screenResolution Résolution d'écran (ex: "1920x1080")
 */
public record ScanRequest(
        String signature,

        @Size(max = 128, message = "Device ID trop long")
        String deviceId,

        DeviceType deviceType,
        DevicePlatform platform,

        @Size(max = 60, message = "Version app trop longue")
        String appVersion,

        @Size(max = 10, message = "Code langue trop long")
        @Pattern(regexp = "^[a-z]{2}(-[A-Z]{2})?$", message = "Format langue invalide (ex: fr, en-US)")
        String language,

        Double latitude,
        Double longitude,

        @Size(max = 512, message = "User-Agent trop long")
        String userAgent,

        String ipAddress,

        @Size(max = 128, message = "Fingerprint trop long")
        String deviceFingerprint,

        @Size(max = 64, message = "Timezone trop long")
        String timezone,

        @Pattern(regexp = "^\\d{1,5}x\\d{1,5}$", message = "Format résolution invalide (ex: 1920x1080)")
        String screenResolution
) {
}

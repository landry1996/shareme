package net.landry.sharemebackend.share.dto;

import net.landry.sharemebackend.share.domain.enums.QrCodeFormat;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Réponse contenant le QR code généré et ses métadonnées.
 *
 * @param tokenId       Identifiant unique du token
 * @param token         Valeur du token encodée dans le QR
 * @param format        Format du QR code (PNG ou SVG)
 * @param imageData     Données de l'image encodées en Base64 (pour PNG) ou contenu SVG brut
 * @param contentType   Type MIME de l'image (image/png ou image/svg+xml)
 * @param expiresAt     Date d'expiration du token
 * @param scanUrl       URL complète pour scanner le QR code
 * @param signature     Signature cryptographique du token pour validation
 * @param createdAt     Date de création
 */
public record QrCodeResponse(
        UUID tokenId,
        String token,
        QrCodeFormat format,
        String imageData,
        String contentType,
        LocalDateTime expiresAt,
        String scanUrl,
        String signature,
        LocalDateTime createdAt
) {
}

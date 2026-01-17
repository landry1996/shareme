package net.landry.sharemebackend.share.dto;

import java.util.List;

/**
 * Résultat de la validation d'un scan QR code.
 *
 * @param valid             Le scan est-il valide ?
 * @param signatureVerified La signature HMAC a-t-elle été vérifiée ?
 * @param suspicious        Activité suspecte détectée ?
 * @param blocked           Scan bloqué (rate limit ou fraude) ?
 * @param warnings          Liste des avertissements
 * @param blockReason       Raison du blocage si applicable
 * @param scanId            ID de l'événement de scan enregistré
 */
public record ScanValidationResult(
        boolean valid,
        boolean signatureVerified,
        boolean suspicious,
        boolean blocked,
        List<String> warnings,
        String blockReason,
        String scanId
) {
    public static ScanValidationResult success(String scanId, boolean signatureVerified) {
        return new ScanValidationResult(true, signatureVerified, false, false, List.of(), null, scanId);
    }

    public static ScanValidationResult suspicious(String scanId, boolean signatureVerified, List<String> warnings) {
        return new ScanValidationResult(true, signatureVerified, true, false, warnings, null, scanId);
    }

    public static ScanValidationResult blocked(String reason) {
        return new ScanValidationResult(false, false, true, true, List.of(), reason, null);
    }

    public static ScanValidationResult invalid(String reason) {
        return new ScanValidationResult(false, false, false, false, List.of(), reason, null);
    }
}

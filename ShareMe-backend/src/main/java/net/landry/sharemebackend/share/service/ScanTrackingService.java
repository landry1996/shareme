package net.landry.sharemebackend.share.service;

import net.landry.sharemebackend.share.dto.ScanRequest;
import net.landry.sharemebackend.share.dto.ScanValidationResult;

import java.util.UUID;

/**
 * Service de traçabilité et validation des scans QR.
 * Gère la détection d'anomalies, le rate limiting par fingerprint,
 * et l'enrichissement des données de scan.
 */
public interface ScanTrackingService {

    /**
     * Valide et enregistre un scan de QR code.
     *
     * @param token       Valeur du token scanné
     * @param request     Données de la requête de scan
     * @param clientIp    Adresse IP du client (extraite par le contrôleur)
     * @return Résultat de la validation
     */
    ScanValidationResult validateAndTrackScan(String token, ScanRequest request, String clientIp);

    /**
     * Vérifie si un scan est potentiellement frauduleux.
     *
     * @param tokenId      ID du token
     * @param fingerprint  Empreinte de l'appareil
     * @param ipAddress    Adresse IP
     * @return true si le scan semble frauduleux
     */
    boolean isSuspiciousScan(UUID tokenId, String fingerprint, String ipAddress);

    /**
     * Compte le nombre de scans récents pour un token depuis une IP donnée.
     *
     * @param tokenId   ID du token
     * @param ipAddress Adresse IP
     * @param minutes   Fenêtre de temps en minutes
     * @return Nombre de scans
     */
    long countRecentScansFromIp(UUID tokenId, String ipAddress, int minutes);

    /**
     * Compte le nombre de scans récents pour un token depuis un fingerprint donné.
     *
     * @param tokenId     ID du token
     * @param fingerprint Empreinte de l'appareil
     * @param minutes     Fenêtre de temps en minutes
     * @return Nombre de scans
     */
    long countRecentScansFromFingerprint(UUID tokenId, String fingerprint, int minutes);
}

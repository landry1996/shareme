package net.landry.sharemebackend.share.service;

import net.landry.sharemebackend.share.domain.enums.QrCodeFormat;
import net.landry.sharemebackend.share.dto.QrCodeGenerateRequest;
import net.landry.sharemebackend.share.dto.QrCodeResponse;

import java.util.UUID;

/**
 * Service de génération de QR codes sécurisés.
 * Supporte la génération PNG/SVG avec signature cryptographique.
 */
public interface QrCodeService {

    /**
     * Génère un QR code pour un token existant.
     *
     * @param ownerUserId ID du propriétaire du token
     * @param tokenId     ID du token
     * @param format      Format de sortie (PNG ou SVG)
     * @param size        Taille en pixels (défaut: 300)
     * @return QrCodeResponse contenant l'image et les métadonnées
     */
    QrCodeResponse generateQrCode(UUID ownerUserId, UUID tokenId, QrCodeFormat format, Integer size);

    /**
     * Génère un QR code avec options avancées de personnalisation.
     *
     * @param ownerUserId ID du propriétaire
     * @param tokenId     ID du token
     * @param request     Options de personnalisation
     * @return QrCodeResponse contenant l'image et les métadonnées
     */
    QrCodeResponse generateQrCodeWithOptions(UUID ownerUserId, UUID tokenId, QrCodeGenerateRequest request);

    /**
     * Génère les données brutes du QR code (bytes) pour téléchargement direct.
     *
     * @param ownerUserId ID du propriétaire
     * @param tokenId     ID du token
     * @param format      Format de sortie
     * @param size        Taille en pixels
     * @return Bytes de l'image
     */
    byte[] generateQrCodeBytes(UUID ownerUserId, UUID tokenId, QrCodeFormat format, Integer size);

    /**
     * Vérifie la signature d'un token scanné.
     *
     * @param token     Valeur du token
     * @param signature Signature à vérifier
     * @return true si la signature est valide
     */
    boolean verifyTokenSignature(String token, String signature);

    /**
     * Génère une signature pour un token.
     *
     * @param token Valeur du token
     * @return Signature HMAC-SHA256
     */
    String signToken(String token);
}

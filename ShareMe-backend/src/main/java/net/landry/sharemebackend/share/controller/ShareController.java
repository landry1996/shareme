package net.landry.sharemebackend.share.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.landry.sharemebackend.auth.annotations.IsOwner;
import net.landry.sharemebackend.contactprofile.dto.PublicContactProfileDto;
import net.landry.sharemebackend.share.domain.enums.QrCodeFormat;
import net.landry.sharemebackend.share.dto.*;
import net.landry.sharemebackend.share.service.QrCodeService;
import net.landry.sharemebackend.share.service.ScanTrackingService;
import net.landry.sharemebackend.share.service.ShareService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/share")
@RequiredArgsConstructor
@Tag(name = "Share", description = "API de partage et génération de QR codes")
public class ShareController {

    private final ShareService shareService;
    private final QrCodeService qrCodeService;
    private final ScanTrackingService scanTrackingService;

    // -------------------------------------------------------------------------
    // Token Management
    // -------------------------------------------------------------------------

    @IsOwner
    @PostMapping("/users/{userId}/tokens")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer un token de partage", description = "Génère un nouveau token QR pour partager un profil")
    public ShareTokenResponse createShareToken(
            @PathVariable UUID userId,
            @Valid @RequestBody ShareTokenCreateRequest request
    ) {
        return shareService.createShareToken(userId, request);
    }

    @IsOwner
    @PostMapping("/users/{userId}/tokens/{token}/revoke")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Révoquer un token", description = "Révoque un token de partage existant")
    public void revokeToken(
            @PathVariable UUID userId,
            @PathVariable String token
    ) {
        shareService.revokeToken(userId, token);
    }

    // -------------------------------------------------------------------------
    // QR Code Generation
    // -------------------------------------------------------------------------

    @IsOwner
    @GetMapping("/users/{userId}/tokens/{tokenId}/qr")
    @Operation(summary = "Générer un QR code", description = "Génère un QR code PNG ou SVG pour un token")
    public QrCodeResponse generateQrCode(
            @PathVariable UUID userId,
            @PathVariable UUID tokenId,
            @RequestParam(name = "format", defaultValue = "PNG") QrCodeFormat format,
            @RequestParam(name = "size", defaultValue = "300") Integer size
    ) {
        return qrCodeService.generateQrCode(userId, tokenId, format, size);
    }

    @IsOwner
    @PostMapping("/users/{userId}/tokens/{tokenId}/qr")
    @Operation(summary = "Générer un QR code personnalisé", description = "Génère un QR code avec options de personnalisation (couleurs, logo, etc.)")
    public QrCodeResponse generateQrCodeWithOptions(
            @PathVariable UUID userId,
            @PathVariable UUID tokenId,
            @Valid @RequestBody QrCodeGenerateRequest request
    ) {
        return qrCodeService.generateQrCodeWithOptions(userId, tokenId, request);
    }

    @IsOwner
    @GetMapping("/users/{userId}/tokens/{tokenId}/qr/download")
    @Operation(summary = "Télécharger le QR code", description = "Télécharge directement l'image QR code")
    public ResponseEntity<byte[]> downloadQrCode(
            @PathVariable UUID userId,
            @PathVariable UUID tokenId,
            @RequestParam(name = "format", defaultValue = "PNG") QrCodeFormat format,
            @RequestParam(name = "size", defaultValue = "300") Integer size
    ) {
        byte[] imageBytes = qrCodeService.generateQrCodeBytes(userId, tokenId, format, size);

        String contentType = format == QrCodeFormat.SVG ? "image/svg+xml" : "image/png";
        String extension = format == QrCodeFormat.SVG ? "svg" : "png";
        String filename = "qrcode-" + tokenId + "." + extension;

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(imageBytes);
    }

    // -------------------------------------------------------------------------
    // Token Resolution & Scanning
    // -------------------------------------------------------------------------

    @GetMapping("/tokens/{token}/profile")
    @Operation(summary = "Résoudre un token", description = "Récupère le profil associé à un token QR scanné")
    public PublicContactProfileDto resolveToken(
            @PathVariable String token,
            @RequestParam(name = "lang", required = false) String lang
    ) {
        return shareService.resolveToken(token, lang);
    }

    @PostMapping("/tokens/{token}/scan")
    @Operation(summary = "Scanner un QR code avec traçabilité", description = "Enregistre un scan avec données enrichies pour traçabilité et anti-fraude")
    public ResponseEntity<ScanValidationResult> scanWithTracking(
            @PathVariable String token,
            @Valid @RequestBody(required = false) ScanRequest request,
            HttpServletRequest httpRequest
    ) {
        String clientIp = extractClientIp(httpRequest);
        ScanRequest scanRequest = request != null ? request : new ScanRequest(
                null, null, null, null, null, null, null, null, null, null, null, null, null
        );

        ScanValidationResult result = scanTrackingService.validateAndTrackScan(token, scanRequest, clientIp);

        if (result.blocked()) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(result);
        }

        return ResponseEntity.ok(result);
    }

    @PostMapping("/tokens/{token}/match")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer un match", description = "Enregistre un événement de match/rencontre")
    public void createMatchForToken(
            @PathVariable String token,
            @Valid @RequestBody MatchCreateRequest request
    ) {
        shareService.createMatchForToken(token, request);
    }

    // -------------------------------------------------------------------------
    // Signature Verification (Public endpoint for mobile app)
    // -------------------------------------------------------------------------

    @GetMapping("/tokens/{token}/verify")
    @Operation(summary = "Vérifier la signature d'un token", description = "Vérifie si la signature HMAC d'un token est valide")
    public ResponseEntity<Boolean> verifySignature(
            @PathVariable String token,
            @RequestParam String signature
    ) {
        boolean valid = qrCodeService.verifyTokenSignature(token, signature);
        return ResponseEntity.ok(valid);
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private String extractClientIp(HttpServletRequest request) {
        // Support proxy headers
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isEmpty()) {
            return forwardedFor.split(",")[0].trim();
        }

        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isEmpty()) {
            return realIp;
        }

        return request.getRemoteAddr();
    }
}

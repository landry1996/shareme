package net.landry.sharemebackend.share.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.landry.sharemebackend.audit.domain.entity.ScanEvent;
import net.landry.sharemebackend.audit.repository.ScanEventRepository;
import net.landry.sharemebackend.common.exception.ResourceNotFoundException;
import net.landry.sharemebackend.share.domain.entity.ShareToken;
import net.landry.sharemebackend.share.domain.enums.ShareTokenStatus;
import net.landry.sharemebackend.share.dto.ScanRequest;
import net.landry.sharemebackend.share.dto.ScanValidationResult;
import net.landry.sharemebackend.share.repository.ShareTokenRepository;
import net.landry.sharemebackend.share.service.QrCodeService;
import net.landry.sharemebackend.share.service.ScanTrackingService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Implémentation du service de traçabilité des scans.
 * Gère la validation, la détection d'anomalies et l'enregistrement des scans.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ScanTrackingServiceImpl implements ScanTrackingService {

    // Seuils de détection d'anomalies
    private static final int MAX_SCANS_PER_IP_PER_MINUTE = 10;
    private static final int MAX_SCANS_PER_FINGERPRINT_PER_HOUR = 50;
    private static final int MAX_DISTINCT_IPS_PER_HOUR = 100;
    private static final int SUSPICIOUS_RAPID_SCAN_SECONDS = 5;

    private final ScanEventRepository scanEventRepository;
    private final ShareTokenRepository shareTokenRepository;
    private final QrCodeService qrCodeService;

    @Value("${application.security.scan.block-suspicious:true}")
    private boolean blockSuspiciousScans;

    @Value("${application.security.scan.require-signature:false}")
    private boolean requireSignature;

    @Override
    @Transactional
    public ScanValidationResult validateAndTrackScan(String token, ScanRequest request, String clientIp) {
        // Récupération et validation du token
        ShareToken shareToken = shareTokenRepository.findByToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("Share token not found"));

        if (shareToken.getStatus() != ShareTokenStatus.ACTIVE) {
            return ScanValidationResult.invalid("Token is no longer active");
        }

        if (shareToken.getExpiresAt() != null && shareToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            return ScanValidationResult.invalid("Token has expired");
        }

        // Vérification de la signature si fournie
        boolean signatureVerified = false;
        if (request.signature() != null) {
            signatureVerified = qrCodeService.verifyTokenSignature(token, request.signature());
            if (requireSignature && !signatureVerified) {
                return ScanValidationResult.invalid("Invalid signature");
            }
        } else if (requireSignature) {
            return ScanValidationResult.invalid("Signature required");
        }

        // Détection d'anomalies
        List<String> warnings = new ArrayList<>();
        boolean suspicious = false;
        String blockReason = null;

        // Rate limiting par IP
        long scansFromIp = countRecentScansFromIp(shareToken.getId(), clientIp, 1);
        if (scansFromIp >= MAX_SCANS_PER_IP_PER_MINUTE) {
            if (blockSuspiciousScans) {
                return ScanValidationResult.blocked("Too many scans from this IP address");
            }
            suspicious = true;
            warnings.add("High scan rate from IP: " + scansFromIp + " scans/min");
        }

        // Rate limiting par fingerprint
        if (request.deviceFingerprint() != null) {
            long scansFromFingerprint = countRecentScansFromFingerprint(
                    shareToken.getId(), request.deviceFingerprint(), 60);
            if (scansFromFingerprint >= MAX_SCANS_PER_FINGERPRINT_PER_HOUR) {
                if (blockSuspiciousScans) {
                    return ScanValidationResult.blocked("Too many scans from this device");
                }
                suspicious = true;
                warnings.add("High scan rate from device: " + scansFromFingerprint + " scans/hour");
            }
        }

        // Détection de scan automatisé (trop d'IPs distinctes)
        long distinctIps = scanEventRepository.countDistinctIpsByShareTokenIdAndScannedAtAfter(
                shareToken.getId(), LocalDateTime.now().minusHours(1));
        if (distinctIps >= MAX_DISTINCT_IPS_PER_HOUR) {
            suspicious = true;
            warnings.add("Unusually high number of distinct IPs: " + distinctIps);
        }

        // Enregistrement du scan
        ScanEvent scanEvent = buildScanEvent(shareToken, request, clientIp, signatureVerified, suspicious, warnings);
        ScanEvent saved = scanEventRepository.save(scanEvent);

        log.info("Scan recorded: tokenId={}, ip={}, suspicious={}, signatureVerified={}",
                shareToken.getId(), clientIp, suspicious, signatureVerified);

        if (suspicious) {
            return ScanValidationResult.suspicious(saved.getId().toString(), signatureVerified, warnings);
        }

        return ScanValidationResult.success(saved.getId().toString(), signatureVerified);
    }

    @Override
    public boolean isSuspiciousScan(UUID tokenId, String fingerprint, String ipAddress) {
        // Vérifie le rate limit par IP
        if (countRecentScansFromIp(tokenId, ipAddress, 1) >= MAX_SCANS_PER_IP_PER_MINUTE) {
            return true;
        }

        // Vérifie le rate limit par fingerprint
        if (fingerprint != null &&
                countRecentScansFromFingerprint(tokenId, fingerprint, 60) >= MAX_SCANS_PER_FINGERPRINT_PER_HOUR) {
            return true;
        }

        return false;
    }

    @Override
    public long countRecentScansFromIp(UUID tokenId, String ipAddress, int minutes) {
        if (ipAddress == null) return 0;
        LocalDateTime since = LocalDateTime.now().minusMinutes(minutes);
        return scanEventRepository.countByShareTokenIdAndIpAddressAndScannedAtAfter(tokenId, ipAddress, since);
    }

    @Override
    public long countRecentScansFromFingerprint(UUID tokenId, String fingerprint, int minutes) {
        if (fingerprint == null) return 0;
        LocalDateTime since = LocalDateTime.now().minusMinutes(minutes);
        return scanEventRepository.countByShareTokenIdAndDeviceFingerprintAndScannedAtAfter(tokenId, fingerprint, since);
    }

    private ScanEvent buildScanEvent(ShareToken token, ScanRequest request, String clientIp,
                                     boolean signatureVerified, boolean suspicious, List<String> warnings) {
        return ScanEvent.builder()
                .ownerUserId(token.getOwnerUserId())
                .shareTokenId(token.getId())
                .scannerDeviceId(request.deviceId())
                .scannerDeviceType(request.deviceType())
                .scannerPlatform(request.platform())
                .scannerAppVersion(request.appVersion())
                .scannerLanguage(request.language())
                .latitude(request.latitude())
                .longitude(request.longitude())
                .userAgent(request.userAgent())
                .ipAddress(clientIp)
                .deviceFingerprint(request.deviceFingerprint())
                .timezone(request.timezone())
                .screenResolution(request.screenResolution())
                .signatureValid(signatureVerified)
                .suspiciousActivity(suspicious)
                .suspiciousReason(suspicious ? String.join("; ", warnings) : null)
                .scannedAt(LocalDateTime.now())
                .build();
    }
}

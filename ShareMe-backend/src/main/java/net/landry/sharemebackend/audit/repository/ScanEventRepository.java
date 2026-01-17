package net.landry.sharemebackend.audit.repository;

import net.landry.sharemebackend.audit.domain.entity.ScanEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface ScanEventRepository extends JpaRepository<ScanEvent, UUID> {

    List<ScanEvent> findByOwnerUserIdOrderByScannedAtDesc(UUID ownerUserId);

    /**
     * Compte les scans récents depuis une IP donnée pour un token.
     */
    @Query("SELECT COUNT(s) FROM ScanEvent s WHERE s.shareTokenId = :tokenId " +
            "AND s.ipAddress = :ipAddress AND s.scannedAt > :since")
    long countByShareTokenIdAndIpAddressAndScannedAtAfter(
            @Param("tokenId") UUID tokenId,
            @Param("ipAddress") String ipAddress,
            @Param("since") LocalDateTime since
    );

    /**
     * Compte les scans récents depuis un fingerprint donné pour un token.
     */
    @Query("SELECT COUNT(s) FROM ScanEvent s WHERE s.shareTokenId = :tokenId " +
            "AND s.deviceFingerprint = :fingerprint AND s.scannedAt > :since")
    long countByShareTokenIdAndDeviceFingerprintAndScannedAtAfter(
            @Param("tokenId") UUID tokenId,
            @Param("fingerprint") String fingerprint,
            @Param("since") LocalDateTime since
    );

    /**
     * Vérifie si un fingerprint a déjà scanné ce token.
     */
    boolean existsByShareTokenIdAndDeviceFingerprint(UUID tokenId, String fingerprint);

    /**
     * Compte le nombre d'IPs distinctes ayant scanné un token dans une période.
     */
    @Query("SELECT COUNT(DISTINCT s.ipAddress) FROM ScanEvent s WHERE s.shareTokenId = :tokenId " +
            "AND s.scannedAt > :since")
    long countDistinctIpsByShareTokenIdAndScannedAtAfter(
            @Param("tokenId") UUID tokenId,
            @Param("since") LocalDateTime since
    );

    /**
     * Liste les scans suspicieux pour un propriétaire.
     */
    List<ScanEvent> findByOwnerUserIdAndSuspiciousActivityTrueOrderByScannedAtDesc(UUID ownerUserId);

    /**
     * Compte les scans d'un token.
     */
    long countByShareTokenId(UUID tokenId);

    /**
     * Liste les scans d'un token spécifique.
     */
    List<ScanEvent> findByShareTokenIdOrderByScannedAtDesc(UUID tokenId);
}

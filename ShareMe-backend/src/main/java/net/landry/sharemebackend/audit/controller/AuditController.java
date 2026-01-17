package net.landry.sharemebackend.audit.controller;

import lombok.RequiredArgsConstructor;
import net.landry.sharemebackend.audit.dto.*;
import net.landry.sharemebackend.audit.service.AuditService;
import net.landry.sharemebackend.auth.annotations.IsOwner;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/audit")
@RequiredArgsConstructor
public class AuditController {

    private final AuditService auditService;

    // Historique des scans de mes QR
    @PreAuthorize("@securityExpression.isOwner(#userId)")
    @GetMapping("/users/{userId}/scans")
    public List<ScanEventDto> getScanHistory(@PathVariable UUID userId) {
        return auditService.getScanHistoryForUser(userId);
    }

    // Historique des "matchs propres"
    @IsOwner
    @GetMapping("/users/{userId}/matches")
    public List<MatchEventDto> getMatches(@PathVariable UUID userId) {
        return auditService.getMatchesForUser(userId);
    }

    @IsOwner
    @GetMapping("/users/{userId}/matches/romantic")
    public List<RomanticMatchGroupDto> getRomanticMatches(@PathVariable UUID userId) {
        return auditService.getRomanticMatchesForUser(userId);
    }

    // Statistiques par appareil : "Depuis quels devices ton QR a été scanné ?"
    @IsOwner
    @GetMapping("/users/{userId}/scans/devices")
    public List<ScanDeviceStatsDto> getScanStatsByDevice(@PathVariable UUID userId) {
        return auditService.getScanStatsByDeviceForUser(userId);
    }

    /**
     * Dashboard combiné pour l'écran "Mon activité".
     * Exemple d'appel:
     *   GET /api/v1/audit/{userId}/dashboard?maxScans=20&maxMatches=10
     */
    @IsOwner
    @GetMapping("/{userId}/dashboard")
    public AuditDashboardDto getDashboard(
            @PathVariable UUID userId,
            @RequestParam(name = "maxScans", defaultValue = "20") int maxScans,
            @RequestParam(name = "maxMatches", defaultValue = "10") int maxMatches
    ) {
        return auditService.getDashboardForUser(userId, maxScans, maxMatches);
    }

}

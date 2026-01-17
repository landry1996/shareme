package net.landry.sharemebackend.audit.dto;

import java.util.List;

public record AuditDashboardDto(
        List<ScanEventDto> recentScans,
        List<MatchEventDto> recentMatches,
        List<ScanDeviceStatsDto> deviceStats
) {}

package net.landry.sharemebackend.audit.service;

import net.landry.sharemebackend.audit.dto.*;
import net.landry.sharemebackend.device.domain.enums.DevicePlatform;
import net.landry.sharemebackend.device.domain.enums.DeviceType;

import java.util.List;
import java.util.UUID;

public interface AuditService {

    void recordScanEvent(UUID ownerUserId,
                         UUID shareTokenId,
                         UUID scannerUserId,
                         String scannerDeviceId,
                         DeviceType deviceType,
                         DevicePlatform platform,
                         String appVersion,
                         String language,
                         Double latitude,
                         Double longitude);

    void recordMatchEvent(UUID ownerUserId,
                          UUID shareTokenId,
                          Double latitude,
                          Double longitude,
                          String locationLabel);

    List<ScanEventDto> getScanHistoryForUser(UUID ownerUserId);
    List<MatchEventDto> getMatchesForUser(UUID ownerUserId);
    List<RomanticMatchGroupDto> getRomanticMatchesForUser(UUID ownerUserId);
    List<ScanDeviceStatsDto> getScanStatsByDeviceForUser(UUID ownerUserId);
    AuditDashboardDto getDashboardForUser(UUID ownerUserId, int maxScans, int maxMatches);
}

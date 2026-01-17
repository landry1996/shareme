package net.landry.sharemebackend.audit.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.landry.sharemebackend.audit.domain.entity.MatchEvent;
import net.landry.sharemebackend.audit.domain.entity.ScanEvent;
import net.landry.sharemebackend.audit.dto.*;
import net.landry.sharemebackend.audit.mapper.ScanEventMapper;
import net.landry.sharemebackend.audit.repository.MatchEventRepository;
import net.landry.sharemebackend.audit.repository.ScanEventRepository;
import net.landry.sharemebackend.audit.service.AuditService;
import net.landry.sharemebackend.contactprofile.domain.entity.ContactProfile;
import net.landry.sharemebackend.contactprofile.repository.ContactProfileRepository;
import net.landry.sharemebackend.device.domain.enums.DevicePlatform;
import net.landry.sharemebackend.device.domain.enums.DeviceType;
import net.landry.sharemebackend.share.domain.entity.ShareToken;
import net.landry.sharemebackend.share.repository.ShareTokenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class AuditServiceImpl implements AuditService {

    private final ScanEventRepository scanEventRepository;
    private final MatchEventRepository matchEventRepository;
    private final ShareTokenRepository shareTokenRepository;
    private final ContactProfileRepository contactProfileRepository;
    private final ScanEventMapper scanEventMapper;

    private static final Comparator<ScanDeviceStatsDto> DEVICE_STATS_COMPARATOR =
            Comparator.comparingLong(ScanDeviceStatsDto::totalScans)
                    .reversed()
                    .thenComparing(ScanDeviceStatsDto::lastScanAt, Comparator.reverseOrder());

    // -------------------------------------------------------------------------
    // Enregistrement des événements
    // -------------------------------------------------------------------------

    @Override
    @Transactional
    public void recordScanEvent(UUID ownerUserId,
                                UUID shareTokenId,
                                UUID scannerUserId,
                                String scannerDeviceId,
                                DeviceType deviceType,
                                DevicePlatform platform,
                                String appVersion,
                                String language,
                                Double latitude,
                                Double longitude) {

        ScanEvent event = ScanEvent.builder()
                .ownerUserId(ownerUserId)
                .shareTokenId(shareTokenId)
                .scannerUserId(scannerUserId)
                .scannerDeviceId(scannerDeviceId)
                .scannerDeviceType(deviceType)
                .scannerPlatform(platform)
                .scannerAppVersion(appVersion)
                .scannerLanguage(language)
                .latitude(latitude)
                .longitude(longitude)
                .build();

        scanEventRepository.save(event);

        log.debug("ScanEvent recorded: ownerUserId={}, shareTokenId={}, scannerDeviceId={}",
                ownerUserId, shareTokenId, scannerDeviceId);
    }

    @Override
    @Transactional
    public void recordMatchEvent(UUID ownerUserId,
                                 UUID shareTokenId,
                                 Double latitude,
                                 Double longitude,
                                 String locationLabel) {

        MatchEvent event = MatchEvent.builder()
                .ownerUserId(ownerUserId)
                .shareTokenId(shareTokenId)
                .latitude(latitude)
                .longitude(longitude)
                .locationLabel(locationLabel)
                .build();

        matchEventRepository.save(event);

        log.debug("MatchEvent recorded: ownerUserId={}, shareTokenId={}, location={}",
                ownerUserId, shareTokenId, locationLabel);
    }

    // -------------------------------------------------------------------------
    // Lecture simple : historiques
    // -------------------------------------------------------------------------
    @Override
    public List<ScanEventDto> getScanHistoryForUser(UUID ownerUserId) {
        return scanEventMapper.toDtoList(
                scanEventRepository.findByOwnerUserIdOrderByScannedAtDesc(ownerUserId)
        );
    }

    @Override
    public List<MatchEventDto> getMatchesForUser(UUID ownerUserId) {
        return matchEventRepository.findByOwnerUserIdOrderByMatchedAtDesc(ownerUserId)
                .stream()
                .map(this::toMatchEventDto)
                .toList();
    }

    // -------------------------------------------------------------------------
    // Dashboard combiné
    // -------------------------------------------------------------------------

    @Override
    public AuditDashboardDto getDashboardForUser(UUID ownerUserId, int maxScans, int maxMatches) {
        // On récupère tout puis on limite côté service (simple, suffisant pour un MVP)
        List<ScanEventDto> allScans = getScanHistoryForUser(ownerUserId);
        List<MatchEventDto> allMatches = getMatchesForUser(ownerUserId);
        List<ScanDeviceStatsDto> deviceStats = getScanStatsByDeviceForUser(ownerUserId);

        List<ScanEventDto> recentScans = allScans.stream()
                .limit(Math.max(maxScans, 0))
                .toList();

        List<MatchEventDto> recentMatches = allMatches.stream()
                .limit(Math.max(maxMatches, 0))
                .toList();

        return new AuditDashboardDto(
                recentScans,
                recentMatches,
                deviceStats
        );
    }

    // -------------------------------------------------------------------------
    // Lecture enrichie : “Romantic matches”
    // -------------------------------------------------------------------------

    @Override
    public List<RomanticMatchGroupDto> getRomanticMatchesForUser(UUID ownerUserId) {
        List<MatchEvent> matchEvents = fetchUserMatchEvents(ownerUserId);

        if (matchEvents.isEmpty()) {
            return Collections.emptyList();
        }

        List<UUID> tokenIds = extractDistinctTokenIds(matchEvents);
        Map<UUID, ShareToken> tokenMap = fetchShareTokensByIds(tokenIds);
        Map<UUID, ContactProfile> profileMap = fetchContactProfilesForTokens(tokenMap);

        Map<UUID, List<MatchEvent>> groupedEvents = groupEventsByShareToken(matchEvents);

        return buildRomanticMatchGroups(groupedEvents, tokenMap, profileMap);
    }

    // -------------------------------------------------------------------------
    // Lecture enrichie : stats par device
    // -------------------------------------------------------------------------

    @Override
    public List<ScanDeviceStatsDto> getScanStatsByDeviceForUser(UUID ownerUserId) {
        List<ScanEvent> events = scanEventRepository.findByOwnerUserIdOrderByScannedAtDesc(ownerUserId);
        return computeDeviceStats(events);
    }

    // -------------------------------------------------------------------------
    // PRIVATE HELPERS : Romantic matches
    // -------------------------------------------------------------------------

    private List<MatchEvent> fetchUserMatchEvents(UUID ownerUserId) {
        return matchEventRepository.findByOwnerUserIdOrderByMatchedAtDesc(ownerUserId);
    }

    private List<UUID> extractDistinctTokenIds(List<MatchEvent> events) {
        return events.stream()
                .map(MatchEvent::getShareTokenId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    private Map<UUID, ShareToken> fetchShareTokensByIds(List<UUID> tokenIds) {
        if (tokenIds.isEmpty()) {
            return Collections.emptyMap();
        }

        return shareTokenRepository.findAllById(tokenIds)
                .stream()
                .collect(Collectors.toMap(ShareToken::getId, Function.identity()));
    }

    private Map<UUID, ContactProfile> fetchContactProfilesForTokens(Map<UUID, ShareToken> tokenMap) {
        if (tokenMap.isEmpty()) {
            return Collections.emptyMap();
        }

        List<UUID> profileIds = tokenMap.values().stream()
                .map(ShareToken::getProfileId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        if (profileIds.isEmpty()) {
            return Collections.emptyMap();
        }

        return contactProfileRepository.findAllById(profileIds)
                .stream()
                .collect(Collectors.toMap(ContactProfile::getId, Function.identity()));
    }

    private Map<UUID, List<MatchEvent>> groupEventsByShareToken(List<MatchEvent> events) {
        return events.stream()
                .filter(e -> e.getShareTokenId() != null)
                .collect(Collectors.groupingBy(MatchEvent::getShareTokenId));
    }

    private List<RomanticMatchGroupDto> buildRomanticMatchGroups(
            Map<UUID, List<MatchEvent>> groupedEvents,
            Map<UUID, ShareToken> tokenMap,
            Map<UUID, ContactProfile> profileMap) {

        return groupedEvents.entrySet().stream()
                .map(entry -> buildRomanticMatchGroup(entry, tokenMap, profileMap))
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(RomanticMatchGroupDto::lastMatchAt).reversed())
                .toList();
    }

    private RomanticMatchGroupDto buildRomanticMatchGroup(
            Map.Entry<UUID, List<MatchEvent>> entry,
            Map<UUID, ShareToken> tokenMap,
            Map<UUID, ContactProfile> profileMap) {

        UUID shareTokenId = entry.getKey();
        List<MatchEvent> matchEvents = entry.getValue();

        if (matchEvents == null || matchEvents.isEmpty()) {
            return null;
        }

        ShareToken token = tokenMap.get(shareTokenId);
        if (token == null) {
            log.debug("Skipping romantic match group: shareTokenId={} not found", shareTokenId);
            return null;
        }

        ContactProfile profile = profileMap.get(token.getProfileId());
        if (profile == null) {
            log.debug("Skipping romantic match group: profileId={} not found", token.getProfileId());
            return null;
        }

        List<MatchEventDto> eventDtos = convertToMatchEventDtos(matchEvents);
        MatchDateRange dateRange = calculateMatchDateRange(matchEvents);

        return new RomanticMatchGroupDto(
                shareTokenId,
                profile.getName(),
                token.getType().name(),
                dateRange.firstMatch(),
                dateRange.lastMatch(),
                matchEvents.size(),
                eventDtos
        );
    }

    private List<MatchEventDto> convertToMatchEventDtos(List<MatchEvent> matchEvents) {
        return matchEvents.stream()
                .map(this::toMatchEventDto)
                .toList();
    }

    private MatchDateRange calculateMatchDateRange(List<MatchEvent> matchEvents) {
        // matchEvents viennent du repo triés par matchedAt DESC
        MatchEvent firstChronological = matchEvents.get(matchEvents.size() - 1);
        MatchEvent lastChronological = matchEvents.get(0);

        return new MatchDateRange(
                firstChronological.getMatchedAt(),
                lastChronological.getMatchedAt()
        );
    }

    // -------------------------------------------------------------------------
    // PRIVATE HELPERS : Stats par device
    // -------------------------------------------------------------------------

    private List<ScanDeviceStatsDto> computeDeviceStats(List<ScanEvent> events) {
        if (events.isEmpty()) {
            return Collections.emptyList();
        }

        return events.stream()
                .filter(this::hasValidDeviceId)
                .collect(Collectors.groupingBy(
                        ScanEvent::getScannerDeviceId,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                this::createDeviceStats
                        )
                ))
                .values().stream()
                .filter(Objects::nonNull)
                .sorted(DEVICE_STATS_COMPARATOR)
                .toList();
    }

    private boolean hasValidDeviceId(ScanEvent event) {
        String deviceId = event.getScannerDeviceId();
        return deviceId != null && !deviceId.isBlank();
    }

    private ScanDeviceStatsDto createDeviceStats(List<ScanEvent> deviceEvents) {
        if (deviceEvents == null || deviceEvents.isEmpty()) {
            return null;
        }

        // deviceEvents sont déjà triés par scannedAt DESC (via le repo)
        ScanEvent lastEvent = deviceEvents.get(0);
        ScanEvent firstEvent = deviceEvents.get(deviceEvents.size() - 1);

        return new ScanDeviceStatsDto(
                lastEvent.getScannerDeviceId(),
                lastEvent.getScannerDeviceType(),
                lastEvent.getScannerPlatform(),
                lastEvent.getScannerAppVersion(),
                deviceEvents.size(),
                firstEvent.getScannedAt(),
                lastEvent.getScannedAt()
        );
    }

    // -------------------------------------------------------------------------
    // Mapping DTOs
    // -------------------------------------------------------------------------

    private ScanEventDto toScanEventDto(ScanEvent e) {
        return new ScanEventDto(
                e.getId(),
                e.getOwnerUserId(),
                e.getShareTokenId(),
                e.getScannerUserId(),
                e.getScannerDeviceId(),
                e.getScannerDeviceType(),
                e.getScannerPlatform(),
                e.getScannerAppVersion(),
                e.getScannerLanguage(),
                e.getLatitude(),
                e.getLongitude(),
                e.getScannedAt()
        );
    }

    private MatchEventDto toMatchEventDto(MatchEvent event) {
        return new MatchEventDto(
                event.getId(),
                event.getOwnerUserId(),
                event.getShareTokenId(),
                event.getLatitude(),
                event.getLongitude(),
                event.getMatchedAt(),
                event.getLocationLabel()
        );
    }

    private record MatchDateRange(LocalDateTime firstMatch, LocalDateTime lastMatch) {}
}


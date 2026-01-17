package net.landry.sharemebackend.audit.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record MatchEventDto(
        UUID id,
        UUID ownerUserId,
        UUID shareTokenId,
        Double latitude,
        Double longitude,
        LocalDateTime matchedAt,
        String locationLabel
) {}

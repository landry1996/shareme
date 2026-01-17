package net.landry.sharemebackend.audit.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record RomanticMatchGroupDto(
        UUID shareTokenId,
        String profileName,        // ex: "Carte Rencontre – Tokyo"
        String tokenType,          // STANDARD / RENCONTRE / ...
        LocalDateTime firstMatchAt,
        LocalDateTime lastMatchAt,
        int totalMatches,
        List<MatchEventDto> events
) {}

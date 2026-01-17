package net.landry.sharemebackend.share.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record ShareTokenResponse(
        UUID id,
        String token,
        LocalDateTime expiresAt,
        Integer maxUses,
        Integer usedCount
) {}

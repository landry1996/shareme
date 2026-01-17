package net.landry.sharemebackend.share.dto;

import java.util.UUID;

public record MatchCreateRequest(
        Double latitude,
        Double longitude,
        String locationLabel,
        UUID scannerUserId
) {}

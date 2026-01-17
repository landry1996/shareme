package net.landry.sharemebackend.share.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import net.landry.sharemebackend.share.domain.enums.ShareTokenType;

import java.time.LocalDateTime;
import java.util.UUID;

public record ShareTokenCreateRequest(
        @NotNull
        UUID profileId,

        @NotNull
        ShareTokenType type,

        @Future
        LocalDateTime expiresAt,

        Integer maxUses,

        // options Ghost / Rencontre / Alias
        Boolean autoDeleteOnUse,
        Boolean oneTimeView,
        LocalDateTime autoDeleteAt,
        String forcedLanguage,
        String aliasPhoneNumber
) {}

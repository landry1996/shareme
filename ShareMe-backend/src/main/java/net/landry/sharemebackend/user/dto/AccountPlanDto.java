package net.landry.sharemebackend.user.dto;

import net.landry.sharemebackend.user.domain.enums.AccountType;

import java.util.List;

public record AccountPlanDto(
        AccountType type,
        String displayName,
        String description,

        // Usage limits
        int maxProfiles,
        int maxDevices,
        int maxActiveTokens,

        // Features toggles
        boolean dynamicQr,
        boolean aliasPhone,
        boolean ghostMode,
        boolean autoDeleteQr,
        boolean analyticsAccess,
        boolean matchMemory,
        boolean multiLanguageQr,
        boolean customAvatar3D,
        boolean exportToCrm,

        // Optional UI display list
        List<String> highlights
) {}

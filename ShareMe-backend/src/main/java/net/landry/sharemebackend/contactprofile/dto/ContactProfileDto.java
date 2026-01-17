package net.landry.sharemebackend.contactprofile.dto;

import net.landry.sharemebackend.contactprofile.domain.enums.ProfileType;
import java.time.LocalDateTime;
import java.util.UUID;

public record ContactProfileDto(
        UUID id,
        UUID userId,
        ProfileType type,
        String name,
        String photoUrl,
        String avatar3dConfig,
        String phoneNumber,
        String whatsappNumber,
        String lineId,
        String email,
        String instagram,
        String facebook,
        String website,
        String company,
        String jobTitle,
        String address,
        String notes,
        String language,
        boolean isDefault,
        String visibilitySettings,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}

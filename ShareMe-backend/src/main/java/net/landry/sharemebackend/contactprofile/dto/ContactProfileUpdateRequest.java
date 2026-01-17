package net.landry.sharemebackend.contactprofile.dto;

import jakarta.validation.constraints.Size;
import net.landry.sharemebackend.contactprofile.domain.enums.ProfileType;

public record ContactProfileUpdateRequest(
        ProfileType type,
        @Size(max = 80)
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
        String visibilitySettings
) {}

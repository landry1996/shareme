package net.landry.sharemebackend.contactprofile.dto;


import net.landry.sharemebackend.contactprofile.domain.enums.ProfileType;

public record PublicContactProfileDto(
        ProfileType type,
        String displayName,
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
        String language
) {}

package net.landry.sharemebackend.user.dto;

import jakarta.validation.constraints.Size;

public record UserUpdateRequest(

        @Size(max = 160)
        String displayName,

        @Size(max = 80)
        String firstName,

        @Size(max = 80)
        String lastName,

        String preferredLanguage,

        String avatarUrl
) {}

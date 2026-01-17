package net.landry.sharemebackend.auth.domain.enums;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum Permission {

    // Gestion du profil de contact
    CONTACT_PROFILE_READ,
    CONTACT_PROFILE_CREATE,
    CONTACT_PROFILE_UPDATE,
    CONTACT_PROFILE_DELETE,

    // Partage / QR / tokens
    SHARE_TOKEN_READ,
    SHARE_TOKEN_CREATE,
    SHARE_TOKEN_REVOKE,
    SHARE_TOKEN_ANALYTICS,   // stats, historique

    // Devices
    DEVICE_READ,
    DEVICE_REGISTER,
    DEVICE_DEACTIVATE,

    // Audit / Match Propre
    AUDIT_READ,              // accès au dashboard scans + matches
    MATCH_MEMORY_ACCESS,     // mode “Match Propre” / souvenirs

    // Admin
    USER_READ,
    USER_UPDATE,
    USER_DELETE,
    ADMIN_PANEL_ACCESS
}

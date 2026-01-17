package net.landry.sharemebackend.share.domain.enums;

public enum ShareTokenType {
    STANDARD,   // partage normal
    GHOST,      // mode “Secret Share”
    RENCONTRE,  // mode rencontre (WhatsApp jetable, 48h)
    EVENT       // QR pour événements / conférences
}

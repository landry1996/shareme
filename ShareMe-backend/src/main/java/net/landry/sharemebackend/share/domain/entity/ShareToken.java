package net.landry.sharemebackend.share.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import net.landry.sharemebackend.share.domain.enums.ShareTokenStatus;
import net.landry.sharemebackend.share.domain.enums.ShareTokenType;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "share_tokens",
        indexes = {
                @Index(name = "idx_sharetoken_token", columnList = "token")
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShareToken {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false, unique = true, length = 64)
    private String token; // valeur encodée dans le QR

    @Column(nullable = false)
    private UUID profileId; // FK vers ContactProfile

    @Column(nullable = false)
    private UUID ownerUserId; // propriétaire

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ShareTokenType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private ShareTokenStatus status;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    @Column
    private Integer maxUses;    // null = illimité

    @Column(nullable = false)
    private Integer usedCount;

    // alias & modes spéciaux
    @Column(length = 40)
    private String aliasPhoneNumber; // numéro masqué

    @Column
    private Boolean autoDeleteOnUse; // ghost : supprimer après 1 usage

    @Column
    private Boolean oneTimeView; // ne peut être vu qu’une seule fois

    @Column
    private LocalDateTime autoDeleteAt; // ex: maintenant + 48h pour RENCONTRE

    // multi-langue : forcer une langue pour ce partage
    @Column(length = 10)
    private String forcedLanguage;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void prePersist() {
        createdAt = LocalDateTime.now();
        if (status == null) status = ShareTokenStatus.ACTIVE;
        if (usedCount == null) usedCount = 0;
    }
}

package net.landry.sharemebackend.contactprofile.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import net.landry.sharemebackend.contactprofile.domain.enums.ProfileType;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "contact_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContactProfile {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ProfileType type; // PRO, PRIVATE, SOCIAL, DATING, EVENT

    @Column(nullable = false, length = 80)
    private String name; // "Carte Pro", "Carte Perso", etc.

    // UCC fields
    private String photoUrl;           // URL image
    @Column(columnDefinition = "TEXT")
    private String avatar3dConfig;     // JSON pour avatar 3D / animé

    @Column(length = 40)
    private String phoneNumber;

    @Column(length = 40)
    private String whatsappNumber;

    @Column(length = 80)
    private String lineId;

    @Column(length = 120)
    private String email;

    @Column(length = 160)
    private String instagram;

    @Column(length = 160)
    private String facebook;

    @Column(length = 160)
    private String website;

    @Column(length = 160)
    private String company;

    @Column(length = 160)
    private String jobTitle;

    @Column(length = 255)
    private String address;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(length = 10)
    private String language; // langue par défaut de la carte

    @Column(nullable = false)
    private boolean isDefault;

    /**
     * JSON pour définir les champs visibles côté scanner :
     * ex: {"phoneNumber":true,"email":false,"instagram":true}
     */
    @Column(columnDefinition = "TEXT")
    private String visibilitySettings;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
        if (language == null) {
            language = "en";
        }
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

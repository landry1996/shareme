package net.landry.sharemebackend.user.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import net.landry.sharemebackend.user.domain.enums.AccountType;
import net.landry.sharemebackend.user.domain.enums.Role;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "users",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_user_email", columnNames = "email"),
                @UniqueConstraint(name = "uk_user_username", columnNames = "username")
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false, length = 160)
    private String displayName;

    @Column(nullable = false, length = 80)
    private String username;

    @Column(length = 80)
    private String firstName;

    @Column(length = 80)
    private String lastName;

    @Column(nullable = false, length = 180)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AccountType accountType; // FREE / PRO

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Role role;               // USER / PRO_USER / ADMIN

    @Column(length = 512)
    private String avatarUrl;

    // profil de contact par défaut (ContactProfile)
    @Column
    private UUID defaultProfileId;

    // langue préférée pour l’app et le partage
    @Column(length = 10)
    private String preferredLanguage; // "fr", "en", "ja", etc.

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;

        if (accountType == null) {
            accountType = AccountType.FREE;
        }
        if (role == null) {
            role = Role.USER; // rôle par défaut
        }
        if (preferredLanguage == null) {
            preferredLanguage = "en";
        }
        if (displayName == null || displayName.isBlank()) {
            displayName = buildDisplayNameFallback();
        }
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = LocalDateTime.now();
        if (displayName == null || displayName.isBlank()) {
            displayName = buildDisplayNameFallback();
        }
    }

    private String buildDisplayNameFallback() {
        if (firstName != null && !firstName.isBlank()) {
            if (lastName != null && !lastName.isBlank()) {
                return (firstName + " " + lastName).trim();
            }
            return firstName.trim();
        }
        if (username != null && !username.isBlank()) {
            return username.trim();
        }
        if (email != null) {
            int at = email.indexOf('@');
            return at > 0 ? email.substring(0, at) : email;
        }
        return "User";
    }
}

package net.landry.sharemebackend.audit.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "match_events")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchEvent {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private UUID ownerUserId;

    @Column(nullable = false)
    private UUID shareTokenId;

    @Column
    private Double latitude;

    @Column
    private Double longitude;

    @Column(nullable = false)
    private LocalDateTime matchedAt;

    @Column(length = 255)
    private String locationLabel;

    @PrePersist
    void prePersist() {
        if (matchedAt == null) {
            matchedAt = LocalDateTime.now();
        }
    }
}

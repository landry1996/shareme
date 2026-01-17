package net.landry.sharemebackend.audit.repository;

import net.landry.sharemebackend.audit.domain.entity.MatchEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MatchEventRepository extends JpaRepository<MatchEvent, UUID> {

    List<MatchEvent> findByOwnerUserIdOrderByMatchedAtDesc(UUID ownerUserId);
}

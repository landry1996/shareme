package net.landry.sharemebackend.share.repository;

import net.landry.sharemebackend.share.domain.entity.ShareToken;
import net.landry.sharemebackend.share.domain.enums.ShareTokenStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ShareTokenRepository extends JpaRepository<ShareToken, UUID> {

    Optional<ShareToken> findByToken(String token);

    long countByOwnerUserIdAndStatus(UUID ownerUserId, ShareTokenStatus status);
}

package net.landry.sharemebackend.auth.repo;

import net.landry.sharemebackend.auth.domain.entity.Token;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TokenRepository extends JpaRepository<Token, UUID> {

    @Query("""
        SELECT t FROM Token t
        WHERE t.user.id = :userId
          AND t.expired = false
          AND t.revoked = false
    """)
    List<Token> findAllValidTokenByUser(@Param("userId") UUID userId);

    Optional<Token> findByToken(String token);
}

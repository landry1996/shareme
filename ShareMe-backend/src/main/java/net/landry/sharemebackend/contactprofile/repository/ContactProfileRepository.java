package net.landry.sharemebackend.contactprofile.repository;

import net.landry.sharemebackend.contactprofile.domain.entity.ContactProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ContactProfileRepository extends JpaRepository<ContactProfile, UUID> {

    List<ContactProfile> findByUserId(UUID userId);

    long countByUserId(UUID userId);

    boolean existsByUserIdAndIsDefaultTrue(UUID userId);
}
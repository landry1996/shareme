package net.landry.sharemebackend.contactprofile.service.impl;

import lombok.RequiredArgsConstructor;
import net.landry.sharemebackend.common.exception.ResourceLimitExceededException;
import net.landry.sharemebackend.common.exception.ResourceNotFoundException;
import net.landry.sharemebackend.contactprofile.domain.entity.ContactProfile;
import net.landry.sharemebackend.contactprofile.dto.ContactProfileCreateRequest;
import net.landry.sharemebackend.contactprofile.dto.ContactProfileDto;
import net.landry.sharemebackend.contactprofile.dto.ContactProfileUpdateRequest;
import net.landry.sharemebackend.contactprofile.mapper.ContactProfileMapper;
import net.landry.sharemebackend.contactprofile.repository.ContactProfileRepository;
import net.landry.sharemebackend.contactprofile.service.ContactProfileService;
import net.landry.sharemebackend.user.domain.AccountLimits;
import net.landry.sharemebackend.user.domain.entity.User;
import net.landry.sharemebackend.user.repository.UserRepository;
import net.landry.sharemebackend.user.service.AccountLimitsService;
import net.landry.sharemebackend.user.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContactProfileServiceImpl implements ContactProfileService {

    private final ContactProfileRepository profileRepository;
    private final ContactProfileMapper profileMapper;
    private final UserRepository userRepository;
    private final UserService userService;
    private final AccountLimitsService accountLimitsService;

    @Override
    @Transactional
    public ContactProfileDto createProfile(UUID userId, ContactProfileCreateRequest request) {
        User user = getUserOrThrow(userId);

        enforceProfileLimit(user);

        ContactProfile profile = profileMapper.toEntity(request);
        profile.setUserId(userId);

        boolean hasDefault = profileRepository.existsByUserIdAndIsDefaultTrue(userId);
        if (!hasDefault) {
            profile.setDefault(true);
        }

        ContactProfile saved = profileRepository.save(profile);

        if (saved.isDefault()) {
            userService.setDefaultProfile(userId, saved.getId());
        }

        return profileMapper.toDto(saved);
    }

    @Override
    public List<ContactProfileDto> getProfilesForUser(UUID userId) {
        return profileRepository.findByUserId(userId)
                .stream()
                .map(profileMapper::toDto)
                .toList();
    }

    @Override
    public ContactProfileDto getProfileForUser(UUID userId, UUID profileId) {
        ContactProfile profile = getProfileForUserOrThrow(userId, profileId);
        return profileMapper.toDto(profile);
    }

    @Override
    @Transactional
    public ContactProfileDto updateProfile(UUID userId, UUID profileId, ContactProfileUpdateRequest request) {
        ContactProfile profile = getProfileForUserOrThrow(userId, profileId);

        profileMapper.updateEntityFromRequest(request, profile);
        ContactProfile saved = profileRepository.save(profile);

        return profileMapper.toDto(saved);
    }

    @Override
    @Transactional
    public void setDefaultProfile(UUID userId, UUID profileId) {
        // Vérifie que le profil appartient bien au user
        ContactProfile target = getProfileForUserOrThrow(userId, profileId);

        // Met à jour les flags isDefault des profils de l'utilisateur
        List<ContactProfile> profiles = profileRepository.findByUserId(userId);
        for (ContactProfile profile : profiles) {
            boolean shouldBeDefault = profile.getId().equals(profileId);
            if (profile.isDefault() != shouldBeDefault) {
                profile.setDefault(shouldBeDefault);
            }
        }
        profileRepository.saveAll(profiles);

        // Synchroniser le defaultProfileId côté User
        if (!target.isDefault()) {
            target.setDefault(true);
            profileRepository.save(target);
        }
        userService.setDefaultProfile(userId, profileId);
    }

    // -------------------------------------------------------------------------
    // Helpers métier
    // -------------------------------------------------------------------------

    private User getUserOrThrow(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private ContactProfile getProfileForUserOrThrow(UUID userId, UUID profileId) {
        ContactProfile profile = profileRepository.findById(profileId)
                .orElseThrow(() -> new ResourceNotFoundException("Contact profile not found"));

        if (!profile.getUserId().equals(userId)) {
            throw new ResourceNotFoundException("Contact profile not found for this user");
        }

        return profile;
    }

    /**
     * Règle business FREE / PRO :
     * - FREE → 1 contact profile max
     * - PRO  → 5 contact profiles max
     */
    private void enforceProfileLimit(User user) {
        long existingCount = profileRepository.countByUserId(user.getId());
        AccountLimits limits = accountLimitsService.getLimits(user.getAccountType());

        if (existingCount >= limits.maxProfiles()) {
            throw new ResourceLimitExceededException(
                    "You reached the maximum number of contact profiles for your plan. " +
                            "Current: %d, Max allowed: %d. Please delete a profile or upgrade your plan."
                                    .formatted(existingCount, limits.maxProfiles())
            );
        }
    }
}

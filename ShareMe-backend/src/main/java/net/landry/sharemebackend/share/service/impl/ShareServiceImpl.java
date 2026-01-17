package net.landry.sharemebackend.share.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.landry.sharemebackend.audit.service.AuditService;
import net.landry.sharemebackend.common.exception.ResourceLimitExceededException;
import net.landry.sharemebackend.common.exception.ResourceNotFoundException;
import net.landry.sharemebackend.contactprofile.domain.entity.ContactProfile;
import net.landry.sharemebackend.contactprofile.dto.PublicContactProfileDto;
import net.landry.sharemebackend.contactprofile.repository.ContactProfileRepository;
import net.landry.sharemebackend.share.domain.entity.ShareToken;
import net.landry.sharemebackend.share.domain.enums.ShareTokenStatus;
import net.landry.sharemebackend.share.domain.enums.ShareTokenType;
import net.landry.sharemebackend.share.dto.MatchCreateRequest;
import net.landry.sharemebackend.share.dto.ShareTokenCreateRequest;
import net.landry.sharemebackend.share.dto.ShareTokenResponse;
import net.landry.sharemebackend.share.helpers.VisibilityHelper;
import net.landry.sharemebackend.share.repository.ShareTokenRepository;
import net.landry.sharemebackend.share.service.ShareService;
import net.landry.sharemebackend.user.domain.AccountLimits;
import net.landry.sharemebackend.user.domain.entity.User;
import net.landry.sharemebackend.user.domain.enums.AccountType;
import net.landry.sharemebackend.user.repository.UserRepository;
import net.landry.sharemebackend.user.service.AccountLimitsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ShareServiceImpl implements ShareService {

    private static final int DEFAULT_EXPIRY_DAYS = 7;
    private static final int RENCONTRE_AUTO_DELETE_HOURS = 48;

    private final ShareTokenRepository shareTokenRepository;
    private final ContactProfileRepository contactProfileRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;
    private final ObjectMapper objectMapper;
    private final AccountLimitsService accountLimitsService;

    @Override
    @Transactional
    public ShareTokenResponse createShareToken(UUID ownerUserId, ShareTokenCreateRequest request) {
        User owner = getUserOrThrow(ownerUserId);
        ContactProfile profile = validateAndGetProfile(ownerUserId, request.profileId());

        // Règle FREE / PRO : limiter le nombre de tokens ACTIFS
        enforceShareTokenLimit(owner);

        ShareToken shareToken = buildShareToken(ownerUserId, profile, request);
        ShareToken saved = shareTokenRepository.save(shareToken);

        log.info("Share token created: type={}, ownerUserId={}, tokenId={}",
                request.type(), ownerUserId, saved.getId());

        return toShareTokenResponse(saved);
    }

    @Override
    @Transactional
    public void revokeToken(UUID ownerUserId, String tokenValue) {
        ShareToken token = findTokenByValue(tokenValue);
        validateTokenOwnership(token, ownerUserId);

        token.setStatus(ShareTokenStatus.REVOKED);
        shareTokenRepository.save(token);

        log.info("Share token revoked: tokenValue={}, ownerUserId={}", tokenValue, ownerUserId);
    }

    @Override
    @Transactional
    public PublicContactProfileDto resolveToken(String tokenValue, String requestedLanguage) {
        ShareToken token = findTokenByValue(tokenValue);

        validateAndUpdateTokenUsage(token);
        shareTokenRepository.save(token);

        ContactProfile profile = contactProfileRepository.findById(token.getProfileId())
                .orElseThrow(() -> new ResourceNotFoundException("Contact profile not found"));

        String languageToUse = determineLanguage(token, requestedLanguage, profile);

        // Enregistrement du scan (device info sera enrichi plus tard côté mobile)
        auditService.recordScanEvent(
                token.getOwnerUserId(),
                token.getId(),
                null,
                null,
                null,
                null,
                null,
                languageToUse,
                null,
                null
        );

        log.info("Share token resolved: tokenValue={}, usedCount={}, ownerUserId={}",
                tokenValue, token.getUsedCount(), token.getOwnerUserId());

        return applyVisibilityFilters(profile, token, languageToUse);
    }

    @Override
    @Transactional
    public void createMatchForToken(String tokenValue, MatchCreateRequest request) {
        ShareToken token = findTokenByValue(tokenValue);

        auditService.recordMatchEvent(
                token.getOwnerUserId(),
                token.getId(),
                request.latitude(),
                request.longitude(),
                request.locationLabel()
        );

        log.info("Match event recorded for tokenId={} ownerUserId={}", token.getId(), token.getOwnerUserId());
    }

    // -------------------------------------------------------------------------
    // Helpers métier
    // -------------------------------------------------------------------------

    private User getUserOrThrow(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private ContactProfile validateAndGetProfile(UUID ownerUserId, UUID profileId) {
        ContactProfile profile = contactProfileRepository.findById(profileId)
                .orElseThrow(() -> new ResourceNotFoundException("Contact profile not found"));

        if (!profile.getUserId().equals(ownerUserId)) {
            throw new ResourceNotFoundException("Contact profile not found for this user");
        }

        return profile;
    }

    /**
     * Règle business FREE/PRO sur le nombre de ShareTokens ACTIFS.
     */
    private void enforceShareTokenLimit(User owner) {
        long activeTokens = shareTokenRepository.countByOwnerUserIdAndStatus(
                owner.getId(), ShareTokenStatus.ACTIVE
        );

        AccountLimits limits = accountLimitsService.getLimits(owner.getAccountType());

        if (activeTokens >= limits.maxActiveTokens()) {
            throw new ResourceLimitExceededException(
                    "You reached the maximum number of active share tokens for your plan. " +
                            "Current: %d, Max allowed: %d. Please revoke an existing token or upgrade your plan."
                                    .formatted(activeTokens, limits.maxActiveTokens())
            );
        }
    }

    private ShareToken buildShareToken(UUID ownerUserId,
                                       ContactProfile profile,
                                       ShareTokenCreateRequest request) {

        LocalDateTime expiresAt = determineExpiryDate(request.expiresAt());
        LocalDateTime autoDeleteAt = determineAutoDeleteDate(request.type(), request.autoDeleteAt());

        return ShareToken.builder()
                .token(generateToken())
                .profileId(profile.getId())
                .ownerUserId(ownerUserId)
                .type(request.type())
                .status(ShareTokenStatus.ACTIVE)
                .expiresAt(expiresAt)
                .maxUses(request.maxUses())
                .usedCount(0)
                .aliasPhoneNumber(request.aliasPhoneNumber())
                .autoDeleteOnUse(request.autoDeleteOnUse())
                .oneTimeView(request.oneTimeView())
                .autoDeleteAt(autoDeleteAt)
                .forcedLanguage(request.forcedLanguage())
                .build();
    }

    private LocalDateTime determineExpiryDate(LocalDateTime requestedExpiry) {
        return requestedExpiry != null
                ? requestedExpiry
                : LocalDateTime.now().plusDays(DEFAULT_EXPIRY_DAYS);
    }

    private LocalDateTime determineAutoDeleteDate(ShareTokenType type, LocalDateTime requestedAutoDelete) {
        if (requestedAutoDelete != null) {
            return requestedAutoDelete;
        }
        if (type == ShareTokenType.RENCONTRE) {
            return LocalDateTime.now().plusHours(RENCONTRE_AUTO_DELETE_HOURS);
        }
        return null;
    }

    private String generateToken() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private ShareTokenResponse toShareTokenResponse(ShareToken token) {
        return new ShareTokenResponse(
                token.getId(),
                token.getToken(),
                token.getExpiresAt(),
                token.getMaxUses(),
                token.getUsedCount()
        );
    }

    private ShareToken findTokenByValue(String tokenValue) {
        return shareTokenRepository.findByToken(tokenValue)
                .orElseThrow(() -> new ResourceNotFoundException("Share token not found"));
    }

    private void validateTokenOwnership(ShareToken token, UUID ownerUserId) {
        if (!token.getOwnerUserId().equals(ownerUserId)) {
            throw new ResourceNotFoundException("Share token not found for this user");
        }
    }

    /**
     * Valide l'état du token et met à jour son statut/compteur si nécessaire.
     * Jette une ResourceNotFoundException si le token n'est plus valide côté consommateur.
     */
    private void validateAndUpdateTokenUsage(ShareToken token) {
        if (token.getStatus() != ShareTokenStatus.ACTIVE) {
            throw new ResourceNotFoundException("Share token expired or revoked");
        }

        LocalDateTime now = LocalDateTime.now();

        if (token.getExpiresAt() != null && token.getExpiresAt().isBefore(now)) {
            token.setStatus(ShareTokenStatus.EXPIRED);
            shareTokenRepository.save(token);
            throw new ResourceNotFoundException("Share token expired");
        }

        if (token.getMaxUses() != null && token.getUsedCount() >= token.getMaxUses()) {
            token.setStatus(ShareTokenStatus.EXPIRED);
            shareTokenRepository.save(token);
            throw new ResourceNotFoundException("Share token max uses reached");
        }

        // Incrément de l'usage
        token.setUsedCount(token.getUsedCount() + 1);

        // Gestion autoDeleteOnUse ou maxUses atteint
        if (Boolean.TRUE.equals(token.getAutoDeleteOnUse())) {
            token.setStatus(ShareTokenStatus.EXPIRED);
        } else if (token.getMaxUses() != null && token.getUsedCount() >= token.getMaxUses()) {
            token.setStatus(ShareTokenStatus.EXPIRED);
        }
    }

    private String determineLanguage(ShareToken token, String requestedLanguage, ContactProfile profile) {
        if (token.getForcedLanguage() != null) {
            return token.getForcedLanguage();
        }
        if (requestedLanguage != null) {
            return requestedLanguage;
        }
        return profile.getLanguage();
    }

    private PublicContactProfileDto applyVisibilityFilters(
            ContactProfile profile,
            ShareToken token,
            String language
    ) {
        Map<String, Boolean> visibility = parseVisibilitySettings(profile.getVisibilitySettings());
        VisibilityHelper visibilityHelper = new VisibilityHelper(visibility);

        return new PublicContactProfileDto(
                profile.getType(),
                profile.getName(),
                profile.getPhotoUrl(),
                profile.getAvatar3dConfig(),
                getPhoneNumber(profile, token, visibilityHelper),
                visibilityHelper.getIfVisible("whatsappNumber", profile.getWhatsappNumber()),
                visibilityHelper.getIfVisible("lineId", profile.getLineId()),
                visibilityHelper.getIfVisible("email", profile.getEmail()),
                visibilityHelper.getIfVisible("instagram", profile.getInstagram()),
                visibilityHelper.getIfVisible("facebook", profile.getFacebook()),
                visibilityHelper.getIfVisible("website", profile.getWebsite()),
                visibilityHelper.getIfVisible("company", profile.getCompany()),
                visibilityHelper.getIfVisible("jobTitle", profile.getJobTitle()),
                visibilityHelper.getIfVisible("address", profile.getAddress()),
                visibilityHelper.getIfVisible("notes", profile.getNotes()),
                language
        );
    }

    private Map<String, Boolean> parseVisibilitySettings(String visibilitySettingsJson) {
        if (visibilitySettingsJson == null || visibilitySettingsJson.isBlank()) {
            return Collections.emptyMap();
        }

        try {
            return objectMapper.readValue(
                    visibilitySettingsJson,
                    new TypeReference<Map<String, Boolean>>() {}
            );
        } catch (Exception e) {
            log.warn("Invalid visibility settings JSON, using default visibility", e);
            return Collections.emptyMap();
        }
    }

    private String getPhoneNumber(ContactProfile profile, ShareToken token, VisibilityHelper visibilityHelper) {
        if (!visibilityHelper.isVisible("phoneNumber")) {
            return null;
        }

        return token.getAliasPhoneNumber() != null
                ? token.getAliasPhoneNumber()
                : profile.getPhoneNumber();
    }
}

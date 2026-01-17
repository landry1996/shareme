package net.landry.sharemebackend.share.service;

import net.landry.sharemebackend.contactprofile.dto.PublicContactProfileDto;
import net.landry.sharemebackend.share.dto.MatchCreateRequest;
import net.landry.sharemebackend.share.dto.ShareTokenCreateRequest;
import net.landry.sharemebackend.share.dto.ShareTokenResponse;

import java.util.UUID;

public interface ShareService {

    ShareTokenResponse createShareToken(UUID ownerUserId, ShareTokenCreateRequest request);

    void revokeToken(UUID ownerUserId, String tokenValue);

    PublicContactProfileDto resolveToken(String tokenValue, String requestedLanguage);
    void createMatchForToken(String tokenValue, MatchCreateRequest request);
}

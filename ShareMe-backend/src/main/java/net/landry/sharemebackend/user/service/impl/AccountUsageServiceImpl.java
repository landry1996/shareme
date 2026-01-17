package net.landry.sharemebackend.user.service.impl;

import lombok.RequiredArgsConstructor;
import net.landry.sharemebackend.common.exception.ResourceNotFoundException;
import net.landry.sharemebackend.contactprofile.repository.ContactProfileRepository;
import net.landry.sharemebackend.device.repository.DeviceRepository;
import net.landry.sharemebackend.share.domain.enums.ShareTokenStatus;
import net.landry.sharemebackend.share.repository.ShareTokenRepository;
import net.landry.sharemebackend.user.domain.AccountLimits;
import net.landry.sharemebackend.user.domain.entity.User;
import net.landry.sharemebackend.user.domain.enums.AccountType;
import net.landry.sharemebackend.user.dto.AccountUsageDto;
import net.landry.sharemebackend.user.dto.ResourceUsageDto;
import net.landry.sharemebackend.user.repository.UserRepository;
import net.landry.sharemebackend.user.service.AccountLimitsService;
import net.landry.sharemebackend.user.service.AccountUsageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccountUsageServiceImpl implements AccountUsageService {

    private final UserRepository userRepository;
    private final ContactProfileRepository profileRepository;
    private final DeviceRepository deviceRepository;
    private final ShareTokenRepository shareTokenRepository;
    private final AccountLimitsService accountLimitsService;

    @Override
    public AccountUsageDto getUsageForUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        AccountType accountType = user.getAccountType();
        AccountLimits limits = accountLimitsService.getLimits(accountType);

        long profilesCount = profileRepository.countByUserId(userId);
        long devicesCount = deviceRepository.countByUserIdAndActiveTrue(userId);
        long activeTokensCount = shareTokenRepository.countByOwnerUserIdAndStatus(
                userId, ShareTokenStatus.ACTIVE
        );

        ResourceUsageDto profilesUsage = toResourceUsage(profilesCount, limits.maxProfiles());
        ResourceUsageDto devicesUsage = toResourceUsage(devicesCount, limits.maxDevices());
        ResourceUsageDto shareTokensUsage = toResourceUsage(activeTokensCount, limits.maxActiveTokens());

        return new AccountUsageDto(
                userId,
                accountType,
                profilesUsage,
                devicesUsage,
                shareTokensUsage
        );
    }

    private ResourceUsageDto toResourceUsage(long current, int maxAllowed) {
        if (maxAllowed == Integer.MAX_VALUE) {
            return ResourceUsageDto.ofUnlimited(current);
        }
        return ResourceUsageDto.ofLimited(current, maxAllowed);
    }

}

package net.landry.sharemebackend.user.service;

import net.landry.sharemebackend.user.dto.AccountUsageDto;

import java.util.UUID;

public interface AccountUsageService {

    AccountUsageDto getUsageForUser(UUID userId);
}

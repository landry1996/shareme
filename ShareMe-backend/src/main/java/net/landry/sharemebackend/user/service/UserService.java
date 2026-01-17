package net.landry.sharemebackend.user.service;

import net.landry.sharemebackend.user.domain.enums.AccountType;
import net.landry.sharemebackend.user.dto.UserDto;
import net.landry.sharemebackend.user.dto.UserUpdateRequest;

import java.util.UUID;

public interface UserService {

    UserDto getById(UUID id);

    UserDto getByEmail(String email);

    UserDto updateUser(UUID id, UserUpdateRequest request);

    UserDto upgradeAccount(UUID id, AccountType targetType);

    void setDefaultProfile(UUID userId, UUID profileId);
}

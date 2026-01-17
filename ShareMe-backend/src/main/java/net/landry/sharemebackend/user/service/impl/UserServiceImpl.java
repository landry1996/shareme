package net.landry.sharemebackend.user.service.impl;

import lombok.RequiredArgsConstructor;
import net.landry.sharemebackend.common.exception.ResourceNotFoundException;
import net.landry.sharemebackend.user.domain.entity.User;
import net.landry.sharemebackend.user.domain.enums.AccountType;
import net.landry.sharemebackend.user.dto.UserDto;
import net.landry.sharemebackend.user.dto.UserUpdateRequest;
import net.landry.sharemebackend.user.mapper.UserMapper;
import net.landry.sharemebackend.user.repository.UserRepository;
import net.landry.sharemebackend.user.service.UserService;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    public UserDto getById(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return userMapper.toDto(user);
    }

    @Override
    public UserDto getByEmail(String email) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return userMapper.toDto(user);
    }

    @Override
    public UserDto updateUser(UUID id, UserUpdateRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        userMapper.updateUserFromRequest(request, user);
        User saved = userRepository.save(user);
        return userMapper.toDto(saved);
    }

    @Override
    public UserDto upgradeAccount(UUID id, AccountType targetType) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getAccountType() == AccountType.PRO && targetType == AccountType.PRO) {
            return userMapper.toDto(user);
        }

        user.setAccountType(targetType);
        User saved = userRepository.save(user);
        return userMapper.toDto(saved);
    }

    @Override
    public void setDefaultProfile(UUID userId, UUID profileId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        user.setDefaultProfileId(profileId);
        userRepository.save(user);
    }
}

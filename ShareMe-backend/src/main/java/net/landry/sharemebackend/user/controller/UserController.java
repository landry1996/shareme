package net.landry.sharemebackend.user.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.landry.sharemebackend.auth.annotations.IsOwner;
import net.landry.sharemebackend.user.dto.UpgradeAccountRequest;
import net.landry.sharemebackend.user.dto.UserDto;
import net.landry.sharemebackend.user.dto.UserUpdateRequest;
import net.landry.sharemebackend.user.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @IsOwner
    @GetMapping("/{id}")
    public UserDto getById(@PathVariable UUID id) {
        return userService.getById(id);
    }

    @IsOwner
    @PatchMapping("/{id}")
    public UserDto update(
            @PathVariable UUID id,
            @Valid @RequestBody UserUpdateRequest request
    ) {
        return userService.updateUser(id, request);
    }

    @IsOwner
    @PostMapping("/{id}/upgrade")
    public UserDto upgradeAccount(
            @PathVariable UUID id,
            @Valid @RequestBody UpgradeAccountRequest request
    ) {
        return userService.upgradeAccount(id, request.targetType());
    }
}

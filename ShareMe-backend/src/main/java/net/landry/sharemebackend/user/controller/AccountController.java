package net.landry.sharemebackend.user.controller;

import lombok.RequiredArgsConstructor;
import net.landry.sharemebackend.auth.annotations.IsOwner;
import net.landry.sharemebackend.user.dto.AccountUsageDto;
import net.landry.sharemebackend.user.service.AccountUsageService;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/account")
@RequiredArgsConstructor
public class AccountController {

    private final AccountUsageService accountUsageService;

    @IsOwner
    @GetMapping("/{userId}/usage")
    public AccountUsageDto getAccountUsage(@PathVariable UUID userId) {
        return accountUsageService.getUsageForUser(userId);
    }
}

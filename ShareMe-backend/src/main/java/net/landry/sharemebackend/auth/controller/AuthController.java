package net.landry.sharemebackend.auth.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.landry.sharemebackend.auth.domain.entity.UserPrincipal;
import net.landry.sharemebackend.auth.dto.AuthResponse;
import net.landry.sharemebackend.auth.dto.LoginRequest;
import net.landry.sharemebackend.auth.dto.LogoutRequest;
import net.landry.sharemebackend.auth.dto.RefreshTokenRequest;
import net.landry.sharemebackend.auth.dto.RegisterRequest;
import net.landry.sharemebackend.auth.service.AuthService;
import net.landry.sharemebackend.auth.dto.UserSummaryDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;

    // ========================================================================
    // REGISTER
    // ========================================================================
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        log.info("API /auth/register called for email={}", request.email());
        return authService.register(request);
    }

    // ========================================================================
    // LOGIN
    // ========================================================================
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        log.info("API /auth/login called for login={}", request.emailOrUsername());
        return authService.login(request);
    }

    // ========================================================================
    // REFRESH TOKEN
    // ========================================================================
    @PostMapping("/refresh")
    public AuthResponse refresh(@Valid @RequestBody RefreshTokenRequest request) {
        log.info("API /auth/refresh called");
        return authService.refresh(request);
    }

    // ========================================================================
    // LOGOUT
    // ========================================================================
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody LogoutRequest request) {
        log.info("API /auth/logout called");
        authService.logout(request);
        return ResponseEntity.noContent().build();
    }

    // ========================================================================
    // ME (profil courant) – optionnel mais très pratique pour le front
    // ========================================================================
    @GetMapping("/me")
    public UserSummaryDto me(@AuthenticationPrincipal UserPrincipal principal) {
        if (principal == null) {

            throw new AuthenticationCredentialsNotFoundException(
                    "No authenticated user"
            );
        }
        return new UserSummaryDto(
                principal.getDomainUser().getId(),
                principal.getDomainUser().getEmail(),
                principal.getDomainUser().getUsername(),
                principal.getDomainUser().getFirstName(),
                principal.getDomainUser().getLastName(),
                principal.getDomainUser().getAccountType(),
                principal.getDomainUser().getAvatarUrl()
        );
    }
}

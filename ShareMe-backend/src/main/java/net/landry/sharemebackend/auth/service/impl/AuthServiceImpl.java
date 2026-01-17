package net.landry.sharemebackend.auth.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.landry.sharemebackend.auth.configs.JwtProps;
import net.landry.sharemebackend.auth.configs.JwtService;
import net.landry.sharemebackend.auth.domain.entity.Token;
import net.landry.sharemebackend.auth.domain.entity.UserPrincipal;
import net.landry.sharemebackend.auth.domain.enums.TokenType;
import net.landry.sharemebackend.auth.dto.*;
import net.landry.sharemebackend.auth.repo.TokenRepository;
import net.landry.sharemebackend.auth.service.AuthService;
import net.landry.sharemebackend.common.exception.ResourceAlreadyExistsException;
import net.landry.sharemebackend.common.exception.ResourceNotFoundException;
import net.landry.sharemebackend.user.domain.entity.User;
import net.landry.sharemebackend.user.domain.enums.AccountType;
import net.landry.sharemebackend.user.domain.enums.Role;
import net.landry.sharemebackend.user.dto.AccountPlanDto;
import net.landry.sharemebackend.user.dto.AccountUsageDto;
import net.landry.sharemebackend.user.repository.UserRepository;
import net.landry.sharemebackend.user.service.AccountPlanService;
import net.landry.sharemebackend.user.service.AccountUsageService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProps jwtProps;
    private final TokenRepository tokenRepository;
    private final AccountPlanService accountPlanService;
    private final AccountUsageService accountUsageService;

    // ========================================================================
    // REGISTER
    // ========================================================================

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {

        validateRegisterUniqueness(request);

        String displayName = buildDisplayName(
                request.firstName(),
                request.lastName(),
                request.username(),
                request.email()
        );

        AccountType accountType = request.requestedAccountType() != null
                ? request.requestedAccountType()
                : AccountType.FREE;

        User user = User.builder()
                .email(request.email())
                .username(request.username())
                .firstName(request.firstName())
                .lastName(request.lastName())
                .displayName(displayName)
                .passwordHash(passwordEncoder.encode(request.password()))
                .accountType(accountType)
                .role(Role.USER)
                .build();

        User saved = userRepository.save(user);

        log.info(" User registered: id={}, email={}, username={}",
                saved.getId(), saved.getEmail(), saved.getUsername());

        TokenBundle tokens = issueTokensForUser(saved);

        AccountPlanDto plan = accountPlanService.getPlan(saved.getAccountType());
        AccountUsageDto usage = accountUsageService.getUsageForUser(saved.getId());

        return buildAuthResponse(saved, tokens, plan, usage);
    }

    // ========================================================================
    // LOGIN
    // ========================================================================

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {

        String login = request.emailOrUsername();

        User user = findByEmailOrUsername(login)
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

        verifyPassword(request.password(), user.getPasswordHash());

        log.info(" User login: id={}, email={}, username={}",
                user.getId(), user.getEmail(), user.getUsername());

        TokenBundle tokens = issueTokensForUser(user);

        AccountPlanDto plan = accountPlanService.getPlan(user.getAccountType());
        AccountUsageDto usage = accountUsageService.getUsageForUser(user.getId());

        return buildAuthResponse(user, tokens, plan, usage);
    }

    private Optional<User> findByEmailOrUsername(String login) {
        return userRepository.findByEmailIgnoreCase(login)
                .or(() -> userRepository.findByUsernameIgnoreCase(login));
    }

    private void verifyPassword(String rawPassword, String encodedPassword) {
        if (!passwordEncoder.matches(rawPassword, encodedPassword)) {
            throw new BadCredentialsException("Invalid credentials");
        }
    }

    // ========================================================================
    // REFRESH
    // ========================================================================

    @Override
    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        String refreshToken = request.refreshToken();
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new BadCredentialsException("Refresh token is missing");
        }

        String email = jwtService.extractUsername(refreshToken);

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        UserPrincipal principal = new UserPrincipal(user);

        if (!jwtService.isTokenValid(refreshToken, principal)) {
            throw new BadCredentialsException("Invalid refresh token");
        }

        // On ne touche pas au refresh token, on génère seulement un nouveau access token
        String newAccessToken = jwtService.generateToken(principal);
        revokeAllUserTokens(user.getId());
        saveUserToken(user, newAccessToken);

        long expiresInSeconds = jwtProps.getExpiration() / 1000L;

        TokenBundle tokens = new TokenBundle(newAccessToken, refreshToken, expiresInSeconds);

        AccountPlanDto plan = accountPlanService.getPlan(user.getAccountType());
        AccountUsageDto usage = accountUsageService.getUsageForUser(user.getId());

        log.info("Token refreshed for user id={}", user.getId());

        return buildAuthResponse(user, tokens, plan, usage);
    }

    // ========================================================================
    // LOGOUT
    // ========================================================================

    @Override
    @Transactional
    public void logout(LogoutRequest request) {
        String refreshToken = request.refreshToken();
        if (refreshToken == null || refreshToken.isBlank()) {
            return;
        }

        try {
            String email = jwtService.extractUsername(refreshToken);
            userRepository.findByEmailIgnoreCase(email).ifPresent(user -> {
                revokeAllUserTokens(user.getId());
                log.info("User logged out: id={}, email={}", user.getId(), user.getEmail());
            });
        } catch (Exception e) {
            log.warn("Error during logout (token parsing): {}", e.getMessage());
        }
    }

    // ========================================================================
    // Helpers : tokens / réponse
    // ========================================================================

    private TokenBundle issueTokensForUser(User user) {
        // On révoque les anciens tokens avant d’en créer de nouveaux
        revokeAllUserTokens(user.getId());

        UserPrincipal principal = new UserPrincipal(user);

        String accessToken = jwtService.generateToken(principal);
        String refreshToken = jwtService.generateRefreshToken(principal);

        saveUserToken(user, accessToken);

        long expiresInSeconds = jwtProps.getExpiration() / 1000L;

        return new TokenBundle(accessToken, refreshToken, expiresInSeconds);
    }

    private void saveUserToken(User user, String jwtToken) {
        Token token = Token.builder()
                .token(jwtToken)
                .tokenType(TokenType.BEARER)
                .expired(false)
                .revoked(false)
                .user(user)
                .build();
        tokenRepository.save(token);
    }

    private void revokeAllUserTokens(UUID userId) {
        var validTokens = tokenRepository.findAllValidTokenByUser(userId);
        if (validTokens.isEmpty()) {
            return;
        }

        validTokens.forEach(t -> {
            t.setExpired(true);
            t.setRevoked(true);
        });
        tokenRepository.saveAll(validTokens);
    }

    private AuthResponse buildAuthResponse(
            User user,
            TokenBundle tokens,
            AccountPlanDto plan,
            AccountUsageDto usage
    ) {
        return new AuthResponse(
                tokens.accessToken(),
                tokens.refreshToken(),
                "Bearer",
                tokens.expiresInSeconds(),
                toUserSummary(user),
                plan,
                usage
        );
    }

    // ========================================================================
    // Helpers : validation et utilitaires
    // ========================================================================

    private void validateRegisterUniqueness(RegisterRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ResourceAlreadyExistsException("User with this email already exists");
        }
        if (request.username() != null
                && !request.username().isBlank()
                && userRepository.existsByUsernameIgnoreCase(request.username())) {
            throw new ResourceAlreadyExistsException("User with this username already exists");
        }
    }

    /**
     * Construit un displayName “intelligent” à partir des infos disponibles.
     */
    private String buildDisplayName(String firstName, String lastName, String username, String email) {
        if (firstName != null && !firstName.isBlank()) {
            if (lastName != null && !lastName.isBlank()) {
                return (firstName + " " + lastName).trim();
            }
            return firstName.trim();
        }
        if (username != null && !username.isBlank()) {
            return username.trim();
        }
        if (email != null) {
            int atIndex = email.indexOf('@');
            return atIndex > 0 ? email.substring(0, atIndex) : email;
        }
        return "User";
    }

    private UserSummaryDto toUserSummary(User user) {
        return new UserSummaryDto(
                user.getId(),
                user.getEmail(),
                user.getUsername(),
                user.getFirstName(),
                user.getLastName(),
                user.getAccountType(),
                user.getAvatarUrl()
        );
    }

    // ========================================================================
    // Records internes
    // ========================================================================

    /**
     * Petit record interne pour regrouper les infos de token.
     */
    private record TokenBundle(
            String accessToken,
            String refreshToken,
            long expiresInSeconds
    ) {}
}

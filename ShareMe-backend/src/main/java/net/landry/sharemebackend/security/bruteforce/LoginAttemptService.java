package net.landry.sharemebackend.security.bruteforce;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.TimeUnit;

/**
 * Service de protection contre les attaques brute force sur le login.
 * Utilise un cache Caffeine pour suivre les tentatives échouées.
 */
@Service
@Slf4j
public class LoginAttemptService {

    private final int maxAttempts;
    private final int blockDurationMinutes;

    /**
     * Cache des tentatives de login par clé (email/username + IP).
     * Structure: clé -> LoginAttemptInfo
     */
    private final Cache<String, LoginAttemptInfo> attemptsCache;

    public LoginAttemptService(
            @Value("${security.bruteforce.max-attempts:5}") int maxAttempts,
            @Value("${security.bruteforce.block-duration-minutes:15}") int blockDurationMinutes) {
        this.maxAttempts = maxAttempts;
        this.blockDurationMinutes = blockDurationMinutes;

        this.attemptsCache = Caffeine.newBuilder()
                .expireAfterWrite(blockDurationMinutes * 2L, TimeUnit.MINUTES)
                .maximumSize(100_000)
                .build();
    }

    /**
     * Enregistre un échec de connexion.
     *
     * @param loginKey Email ou username utilisé pour la tentative
     * @param ipAddress Adresse IP du client
     */
    public void loginFailed(String loginKey, String ipAddress) {
        String cacheKey = buildCacheKey(loginKey, ipAddress);

        LoginAttemptInfo info = attemptsCache.get(cacheKey, k -> new LoginAttemptInfo());
        info.incrementAttempts();

        if (info.getAttempts() >= maxAttempts) {
            info.setBlockedUntil(Instant.now().plus(Duration.ofMinutes(blockDurationMinutes)));
            log.warn("Account blocked due to too many failed login attempts: loginKey={}, ip={}, blockedUntil={}",
                    maskLoginKey(loginKey), ipAddress, info.getBlockedUntil());
        }

        attemptsCache.put(cacheKey, info);
    }

    /**
     * Enregistre un succès de connexion et réinitialise le compteur.
     *
     * @param loginKey Email ou username
     * @param ipAddress Adresse IP du client
     */
    public void loginSucceeded(String loginKey, String ipAddress) {
        String cacheKey = buildCacheKey(loginKey, ipAddress);
        attemptsCache.invalidate(cacheKey);
        log.debug("Login attempt counter reset for: {}", maskLoginKey(loginKey));
    }

    /**
     * Vérifie si un compte est bloqué.
     *
     * @param loginKey Email ou username
     * @param ipAddress Adresse IP du client
     * @return true si le compte est bloqué
     */
    public boolean isBlocked(String loginKey, String ipAddress) {
        String cacheKey = buildCacheKey(loginKey, ipAddress);
        LoginAttemptInfo info = attemptsCache.getIfPresent(cacheKey);

        if (info == null) {
            return false;
        }

        if (info.getBlockedUntil() != null && info.getBlockedUntil().isAfter(Instant.now())) {
            return true;
        }

        // Si le blocage est expiré, vérifier si les tentatives dépassent le max
        return info.getAttempts() >= maxAttempts;
    }

    /**
     * Récupère les informations de blocage.
     *
     * @param loginKey Email ou username
     * @param ipAddress Adresse IP du client
     * @return Informations de blocage ou null
     */
    public BlockInfo getBlockInfo(String loginKey, String ipAddress) {
        String cacheKey = buildCacheKey(loginKey, ipAddress);
        LoginAttemptInfo info = attemptsCache.getIfPresent(cacheKey);

        if (info == null) {
            return new BlockInfo(false, 0, 0, null);
        }

        int remainingAttempts = Math.max(0, maxAttempts - info.getAttempts());
        long secondsUntilUnblock = 0;

        if (info.getBlockedUntil() != null && info.getBlockedUntil().isAfter(Instant.now())) {
            secondsUntilUnblock = Duration.between(Instant.now(), info.getBlockedUntil()).getSeconds();
        }

        boolean blocked = isBlocked(loginKey, ipAddress);

        return new BlockInfo(blocked, info.getAttempts(), remainingAttempts,
                blocked ? secondsUntilUnblock : null);
    }

    /**
     * Récupère le nombre de tentatives restantes.
     *
     * @param loginKey Email ou username
     * @param ipAddress Adresse IP du client
     * @return Nombre de tentatives restantes
     */
    public int getRemainingAttempts(String loginKey, String ipAddress) {
        String cacheKey = buildCacheKey(loginKey, ipAddress);
        LoginAttemptInfo info = attemptsCache.getIfPresent(cacheKey);

        if (info == null) {
            return maxAttempts;
        }

        return Math.max(0, maxAttempts - info.getAttempts());
    }

    private String buildCacheKey(String loginKey, String ipAddress) {
        return loginKey.toLowerCase() + ":" + ipAddress;
    }

    private String maskLoginKey(String loginKey) {
        if (loginKey == null || loginKey.length() <= 4) {
            return "***";
        }
        return loginKey.substring(0, 2) + "***" + loginKey.substring(loginKey.length() - 2);
    }

    /**
     * Informations internes sur les tentatives de connexion.
     */
    private static class LoginAttemptInfo {
        private int attempts = 0;
        private Instant blockedUntil;
        private Instant firstAttemptAt = Instant.now();

        public void incrementAttempts() {
            this.attempts++;
        }

        public int getAttempts() {
            return attempts;
        }

        public Instant getBlockedUntil() {
            return blockedUntil;
        }

        public void setBlockedUntil(Instant blockedUntil) {
            this.blockedUntil = blockedUntil;
        }
    }

    /**
     * Informations publiques sur le blocage.
     */
    public record BlockInfo(
            boolean blocked,
            int attempts,
            int remainingAttempts,
            Long secondsUntilUnblock
    ) {}
}

package net.landry.sharemebackend.security.ratelimit;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * Service central de gestion du rate limiting.
 * Utilise Caffeine pour le cache des buckets par client.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RateLimitService {

    private final RateLimitConfig rateLimitConfig;

    /**
     * Cache des buckets d'authentification par IP.
     * Expire après 1 heure d'inactivité.
     */
    private final Cache<String, Bucket> authBuckets = Caffeine.newBuilder()
            .expireAfterAccess(1, TimeUnit.HOURS)
            .maximumSize(100_000)
            .build();

    /**
     * Cache des buckets API par utilisateur/IP.
     */
    private final Cache<String, Bucket> apiBuckets = Caffeine.newBuilder()
            .expireAfterAccess(1, TimeUnit.HOURS)
            .maximumSize(100_000)
            .build();

    /**
     * Cache des buckets de scan QR par IP.
     */
    private final Cache<String, Bucket> qrScanBuckets = Caffeine.newBuilder()
            .expireAfterAccess(1, TimeUnit.HOURS)
            .maximumSize(100_000)
            .build();

    /**
     * Cache des buckets de génération de tokens par utilisateur.
     */
    private final Cache<String, Bucket> tokenGenBuckets = Caffeine.newBuilder()
            .expireAfterAccess(1, TimeUnit.HOURS)
            .maximumSize(50_000)
            .build();

    /**
     * Vérifie et consomme un token du bucket d'authentification.
     *
     * @param clientId Identifiant du client (IP)
     * @return Résultat de la tentative de consommation
     */
    public RateLimitResult tryConsumeAuth(String clientId) {
        Bucket bucket = authBuckets.get(clientId, k -> rateLimitConfig.createAuthBucket());
        return consumeFromBucket(bucket, "AUTH", clientId);
    }

    /**
     * Vérifie et consomme un token du bucket API.
     *
     * @param clientId Identifiant du client (userId ou IP)
     * @return Résultat de la tentative de consommation
     */
    public RateLimitResult tryConsumeApi(String clientId) {
        Bucket bucket = apiBuckets.get(clientId, k -> rateLimitConfig.createApiBucket());
        return consumeFromBucket(bucket, "API", clientId);
    }

    /**
     * Vérifie et consomme un token du bucket de scan QR.
     *
     * @param clientId Identifiant du client (IP)
     * @return Résultat de la tentative de consommation
     */
    public RateLimitResult tryConsumeQrScan(String clientId) {
        Bucket bucket = qrScanBuckets.get(clientId, k -> rateLimitConfig.createQrScanBucket());
        return consumeFromBucket(bucket, "QR_SCAN", clientId);
    }

    /**
     * Vérifie et consomme un token du bucket de génération de tokens.
     *
     * @param userId Identifiant de l'utilisateur
     * @return Résultat de la tentative de consommation
     */
    public RateLimitResult tryConsumeTokenGeneration(String userId) {
        Bucket bucket = tokenGenBuckets.get(userId, k -> rateLimitConfig.createTokenGenerationBucket());
        return consumeFromBucket(bucket, "TOKEN_GEN", userId);
    }

    private RateLimitResult consumeFromBucket(Bucket bucket, String bucketType, String clientId) {
        ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);

        if (probe.isConsumed()) {
            return RateLimitResult.allowed(probe.getRemainingTokens());
        }

        long waitTimeSeconds = Duration.ofNanos(probe.getNanosToWaitForRefill()).toSeconds();
        log.warn("Rate limit exceeded for {} bucket, clientId={}, retryAfter={}s",
                bucketType, clientId, waitTimeSeconds);

        return RateLimitResult.blocked(waitTimeSeconds, probe.getRemainingTokens());
    }

    /**
     * Réinitialise le bucket d'authentification pour un client.
     * Utile après un login réussi.
     */
    public void resetAuthBucket(String clientId) {
        authBuckets.invalidate(clientId);
    }

    /**
     * Résultat d'une tentative de rate limiting.
     */
    public record RateLimitResult(
            boolean allowed,
            long remainingTokens,
            long retryAfterSeconds
    ) {
        public static RateLimitResult allowed(long remainingTokens) {
            return new RateLimitResult(true, remainingTokens, 0);
        }

        public static RateLimitResult blocked(long retryAfterSeconds, long remainingTokens) {
            return new RateLimitResult(false, remainingTokens, retryAfterSeconds);
        }
    }
}

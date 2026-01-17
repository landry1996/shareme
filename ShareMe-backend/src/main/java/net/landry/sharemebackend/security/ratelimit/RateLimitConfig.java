package net.landry.sharemebackend.security.ratelimit;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * Configuration des buckets de rate limiting.
 * Définit les limites pour différents types d'endpoints.
 */
@Configuration
public class RateLimitConfig {

    /**
     * Bucket pour les endpoints d'authentification (login, register).
     * Limite stricte pour prévenir les attaques brute force.
     * - 5 requêtes par minute
     * - 20 requêtes par heure
     */
    public Bucket createAuthBucket() {
        return Bucket.builder()
                .addLimit(Bandwidth.classic(5, Refill.intervally(5, Duration.ofMinutes(1))))
                .addLimit(Bandwidth.classic(20, Refill.intervally(20, Duration.ofHours(1))))
                .build();
    }

    /**
     * Bucket pour les endpoints API généraux.
     * Limite modérée pour usage normal.
     * - 60 requêtes par minute
     * - 1000 requêtes par heure
     */
    public Bucket createApiBucket() {
        return Bucket.builder()
                .addLimit(Bandwidth.classic(60, Refill.intervally(60, Duration.ofMinutes(1))))
                .addLimit(Bandwidth.classic(1000, Refill.intervally(1000, Duration.ofHours(1))))
                .build();
    }

    /**
     * Bucket pour les endpoints de scan QR (publics).
     * Limite plus permissive car utilisé par des visiteurs.
     * - 30 requêtes par minute
     * - 500 requêtes par heure
     */
    public Bucket createQrScanBucket() {
        return Bucket.builder()
                .addLimit(Bandwidth.classic(30, Refill.intervally(30, Duration.ofMinutes(1))))
                .addLimit(Bandwidth.classic(500, Refill.intervally(500, Duration.ofHours(1))))
                .build();
    }

    /**
     * Bucket pour la création de tokens/QR codes.
     * Limite pour éviter les abus de génération.
     * - 10 requêtes par minute
     * - 100 requêtes par heure
     */
    public Bucket createTokenGenerationBucket() {
        return Bucket.builder()
                .addLimit(Bandwidth.classic(10, Refill.intervally(10, Duration.ofMinutes(1))))
                .addLimit(Bandwidth.classic(100, Refill.intervally(100, Duration.ofHours(1))))
                .build();
    }
}

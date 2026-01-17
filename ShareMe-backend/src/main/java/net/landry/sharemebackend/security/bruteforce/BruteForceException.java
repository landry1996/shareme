package net.landry.sharemebackend.security.bruteforce;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception levée quand un compte est bloqué suite à trop de tentatives de connexion.
 */
@ResponseStatus(HttpStatus.TOO_MANY_REQUESTS)
public class BruteForceException extends RuntimeException {

    private final long secondsUntilUnblock;
    private final int failedAttempts;

    public BruteForceException(String message, long secondsUntilUnblock, int failedAttempts) {
        super(message);
        this.secondsUntilUnblock = secondsUntilUnblock;
        this.failedAttempts = failedAttempts;
    }

    public long getSecondsUntilUnblock() {
        return secondsUntilUnblock;
    }

    public int getFailedAttempts() {
        return failedAttempts;
    }
}

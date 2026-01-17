package net.landry.sharemebackend.common.exception;

import lombok.Getter;

/**
 * Exception levée lorsqu'un scan est bloqué pour cause de rate limiting ou activité suspecte.
 */
@Getter
public class ScanBlockedException extends RuntimeException {

    private final String reason;
    private final long retryAfterSeconds;
    private final boolean suspicious;

    public ScanBlockedException(String reason) {
        this(reason, 60, false);
    }

    public ScanBlockedException(String reason, long retryAfterSeconds, boolean suspicious) {
        super(reason);
        this.reason = reason;
        this.retryAfterSeconds = retryAfterSeconds;
        this.suspicious = suspicious;
    }
}

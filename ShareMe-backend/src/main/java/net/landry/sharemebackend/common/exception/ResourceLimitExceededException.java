package net.landry.sharemebackend.common.exception;

public class ResourceLimitExceededException extends RuntimeException {

    public ResourceLimitExceededException(String message) {
        super(message);
    }
}

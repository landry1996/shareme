package net.landry.sharemebackend.user.dto;

public record ResourceUsageDto(
        long current,
        Integer maxAllowed,
        boolean unlimited
) {
    public static ResourceUsageDto ofLimited(long current, int maxAllowed) {
        return new ResourceUsageDto(current, maxAllowed, false);
    }

    public static ResourceUsageDto ofUnlimited(long current) {
        return new ResourceUsageDto(current, null, true);
    }
}

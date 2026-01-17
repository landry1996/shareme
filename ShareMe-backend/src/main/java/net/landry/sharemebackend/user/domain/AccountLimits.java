package net.landry.sharemebackend.user.domain;

public record AccountLimits(
        int maxProfiles,
        int maxDevices,
        int maxActiveTokens
) {
    public static AccountLimits unlimited() {
        return new AccountLimits(Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE);
    }
}

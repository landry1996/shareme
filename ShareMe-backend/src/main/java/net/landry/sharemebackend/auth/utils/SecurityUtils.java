package net.landry.sharemebackend.auth.utils;

import net.landry.sharemebackend.auth.domain.entity.UserPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.UUID;

public class SecurityUtils {

    public static UUID getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !(auth.getPrincipal() instanceof UserPrincipal principal)) {
            return null;
        }

        return principal.getDomainUser().getId();
    }

    public static boolean isOwner(UUID requestedUserId) {
        UUID currentUser = getCurrentUserId();
        return currentUser != null && currentUser.equals(requestedUserId);
    }
}

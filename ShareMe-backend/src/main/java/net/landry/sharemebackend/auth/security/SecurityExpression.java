package net.landry.sharemebackend.auth.security;

import net.landry.sharemebackend.auth.utils.SecurityUtils;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component("securityExpression")
public class SecurityExpression {

    public boolean isOwner(UUID userId) {
        return SecurityUtils.isOwner(userId);
    }
}

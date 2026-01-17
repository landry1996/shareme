package net.landry.sharemebackend.user.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.landry.sharemebackend.auth.domain.enums.Permission;

import java.util.Set;

import static net.landry.sharemebackend.auth.domain.enums.Permission.*;

@RequiredArgsConstructor
public enum Role {

    USER(Set.of(
            CONTACT_PROFILE_READ,
            CONTACT_PROFILE_CREATE,
            CONTACT_PROFILE_UPDATE,
            CONTACT_PROFILE_DELETE,

            SHARE_TOKEN_READ,
            SHARE_TOKEN_CREATE,
            SHARE_TOKEN_REVOKE,

            DEVICE_READ,
            DEVICE_REGISTER,
            DEVICE_DEACTIVATE
    )),

    PRO_USER(Set.of(
            CONTACT_PROFILE_READ,
            CONTACT_PROFILE_CREATE,
            CONTACT_PROFILE_UPDATE,
            CONTACT_PROFILE_DELETE,

            SHARE_TOKEN_READ,
            SHARE_TOKEN_CREATE,
            SHARE_TOKEN_REVOKE,
            SHARE_TOKEN_ANALYTICS,

            DEVICE_READ,
            DEVICE_REGISTER,
            DEVICE_DEACTIVATE,

            AUDIT_READ,
            MATCH_MEMORY_ACCESS
    )),

    ADMIN(Set.of(
            CONTACT_PROFILE_READ,
            CONTACT_PROFILE_CREATE,
            CONTACT_PROFILE_UPDATE,
            CONTACT_PROFILE_DELETE,

            SHARE_TOKEN_READ,
            SHARE_TOKEN_CREATE,
            SHARE_TOKEN_REVOKE,
            SHARE_TOKEN_ANALYTICS,

            DEVICE_READ,
            DEVICE_REGISTER,
            DEVICE_DEACTIVATE,

            AUDIT_READ,
            MATCH_MEMORY_ACCESS,

            USER_READ,
            USER_UPDATE,
            USER_DELETE,
            ADMIN_PANEL_ACCESS
    ));

    @Getter
    private final Set<Permission> permissions;
}

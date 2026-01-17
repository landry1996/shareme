package net.landry.sharemebackend.auth.domain.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.landry.sharemebackend.auth.domain.enums.Permission;
import net.landry.sharemebackend.user.domain.entity.User;
import net.landry.sharemebackend.user.domain.enums.Role;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Getter
@RequiredArgsConstructor
public final class UserPrincipal implements UserDetails {

    private final User user;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        Role role = user.getRole() != null ? user.getRole() : Role.USER;

        SimpleGrantedAuthority roleAuthority =
                new SimpleGrantedAuthority("ROLE_" + role.name());

        List<SimpleGrantedAuthority> permissionAuthorities = role.getPermissions().stream()
                .map(Permission::name)
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());

        return Stream.concat(Stream.of(roleAuthority), permissionAuthorities.stream())
                .collect(Collectors.toList());
    }

    @Override
    public String getPassword() {
        return user.getPasswordHash();
    }

    @Override
    public String getUsername() {
        // On choisit de s'authentifier par email côté Spring Security
        return user.getEmail();
    }

    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return true; }

    public User getDomainUser() {
        return user;
    }
}

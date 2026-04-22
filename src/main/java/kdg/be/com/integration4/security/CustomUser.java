package kdg.be.com.integration4.security;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.Collection;
import java.util.List;

public class CustomUser extends User {
    private final Long userId;

    private CustomUser(final String username,
                       @Nullable final String password,
                       final Collection<? extends GrantedAuthority> authorities,
                       final Long userId,
                       boolean banned) {
        super(
                username,
                password,
                true,
                true,
                true,
                !banned,
                authorities
        );
        this.userId = userId;
    }

    public Long getUserId() {
        return userId;
    }

    public static CustomUser forApplicationUser(final kdg.be.com.integration4.domain.User applicationUser) {
        return new CustomUser(
                applicationUser.getEmail(),
                "OIDC_USER",
                List.of(new SimpleGrantedAuthority("ROLE_" + applicationUser.getUserRole().name())),
                applicationUser.getId(),
                applicationUser.isBanned()
        );
    }
}
package kdg.be.com.integration4.security;

import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.repository.UserRepository;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.RequestScope;

@Service
@RequestScope(proxyMode = ScopedProxyMode.TARGET_CLASS)
public class AuthenticatedUserService {

    private final UserRepository userRepository;
    private User currentUser;

    public AuthenticatedUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getCurrentUser() {
        if (currentUser != null) {
            return currentUser;
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !(authentication.getPrincipal() instanceof OidcUser oidcUser)) {
            throw new IllegalStateException("No authenticated OIDC user found.");
        }

        String originalUserId = oidcUser.getSubject();

        currentUser = userRepository.findByOriginalId(originalUserId)
                .orElseThrow(() -> new IllegalArgumentException("Authenticated user not found in database."));

        if (currentUser.isBanned()) {
            throw new IllegalStateException("User is banned");
        }

        return currentUser;
    }

    public CustomUser getCurrentCustomUser() {
        User applicationUser = getCurrentUser();
        return CustomUser.forApplicationUser(applicationUser);
    }
}
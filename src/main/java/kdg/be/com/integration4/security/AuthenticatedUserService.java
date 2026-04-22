package kdg.be.com.integration4.security;

import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

@Service
public class AuthenticatedUserService {

    private final UserRepository userRepository;

    public AuthenticatedUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !(authentication.getPrincipal() instanceof OidcUser oidcUser)) {
            throw new IllegalStateException("No authenticated OIDC user found.");
        }

        String originalUserId = oidcUser.getSubject();

        User user = userRepository.findByOriginalId(originalUserId)
                .orElseThrow(() -> new IllegalArgumentException("Authenticated user not found in database."));

        if (user.isBanned()) {
            throw new IllegalStateException("User is banned");
        }

        return user;
    }

    public CustomUser getCurrentCustomUser() {
        User applicationUser = getCurrentUser();
        return CustomUser.forApplicationUser(applicationUser);
    }
}
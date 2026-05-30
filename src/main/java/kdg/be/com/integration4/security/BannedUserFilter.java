package kdg.be.com.integration4.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.  Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class BannedUserFilter extends OncePerRequestFilter {

    private final UserRepository userRepository;

    public BannedUserFilter(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();

        if (path.equals("/banned")) {
            filterChain.doFilter(request, response);
            return;
        }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth != null && auth.getPrincipal() instanceof OidcUser oidcUser) {
            String originalId = oidcUser.getSubject();

            User user = userRepository.findByOriginalId(originalId).orElse(null);

            if (user != null && user.isBanned()) {
                response.sendRedirect("/banned");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}
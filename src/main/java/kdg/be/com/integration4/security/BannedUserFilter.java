package kdg.be.com.integration4.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kdg.be.com.integration4.domain.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class BannedUserFilter extends OncePerRequestFilter {

    private final AuthenticatedUserService authenticatedUserService;

    public BannedUserFilter(AuthenticatedUserService authenticatedUserService) {
        this.authenticatedUserService = authenticatedUserService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        if (request.getRequestURI().equals("/banned")) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            User user = authenticatedUserService.getCurrentUser();

            if (user.isBanned()) {
                response.sendRedirect("/banned");
                return;
            }

        } catch (IllegalStateException | IllegalArgumentException ignored) {
            // no authenticated user
        }

        filterChain.doFilter(request, response);
    }
}
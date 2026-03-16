package kdg.be.com.integration4.security;

import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.repository.UserRepository;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

@Service
public class ProvisioningUserService implements OAuth2UserService<OidcUserRequest, OidcUser> {

    private final OAuth2UserService<OidcUserRequest, OidcUser> delegate;
    private final UserRepository userRepository;

    public ProvisioningUserService(UserRepository userRepository) {
        this.delegate = new OidcUserService();
        this.userRepository = userRepository;
    }

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser user = delegate.loadUser(userRequest);

        String originalUserId = user.getSubject();

        if (!User.isEmailValid(user.getEmail())) {
            throw new OAuth2AuthenticationException("Invalid email address: " + user.getEmail());
        }

        User dbUser = userRepository.findByOriginalId(originalUserId)
                .orElseGet(() -> User.provisionNewUser(originalUserId));

        dbUser.updateInformation(user.getEmail(), user.getFullName());
        userRepository.save(dbUser);

        return user;
    }
}

package kdg.be.com.integration4.security;

import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.repository.UserRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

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

        OidcUser oidcUser = delegate.loadUser(userRequest);

        String originalUserId = oidcUser.getSubject();

        //comment next 3 rows to disable only kdg account
//        if (!User.isEmailValid(oidcUser.getEmail())) {
//            throw new OAuth2AuthenticationException("Invalid email address: " + oidcUser.getEmail());
//        }

        User dbUser = userRepository.findByOriginalId(originalUserId)
                .orElseGet(() -> User.provisionNewUser(originalUserId));

        dbUser.updateInformation(oidcUser.getEmail(), oidcUser.getFullName());
        userRepository.save(dbUser);

        List<GrantedAuthority> authorities = new ArrayList<>(oidcUser.getAuthorities());
        authorities.add(new SimpleGrantedAuthority("ROLE_" + dbUser.getUserRole().name()));

        return new DefaultOidcUser(
                authorities,
                oidcUser.getIdToken(),
                oidcUser.getUserInfo()
        );
    }
}
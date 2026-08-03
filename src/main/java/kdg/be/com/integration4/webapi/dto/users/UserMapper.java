package kdg.be.com.integration4.webapi.dto.users;

import kdg.be.com.integration4.domain.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserSearchDto toDto(User user, String relationshipStatus) {

        String firstName = user.getFirstName() == null ? "" : user.getFirstName();
        String lastName = user.getLastName() == null ? "" : user.getLastName();

        String fullName = (firstName + " " + lastName).trim();

        if (fullName.isBlank()) {
            fullName = user.getEmail() == null
                    ? "Unknown user"
                    : user.getEmail();
        }

        return new UserSearchDto(
                user.getId(),
                fullName,
                user.getEmail(),
                relationshipStatus
        );
    }
}
package kdg.be.com.integration4.util;

import kdg.be.com.integration4.domain.User;

public final class UserUtils {

    private UserUtils() {
    }

    public static String getFullName(User user) {

        String firstName = user.getFirstName() == null ? "" : user.getFirstName();
        String lastName = user.getLastName() == null ? "" : user.getLastName();

        String fullName = (firstName + " " + lastName).trim();

        if (fullName.isBlank()) {
            return user.getEmail() == null ? "Unknown user" : user.getEmail();
        }

        return fullName;
    }
}
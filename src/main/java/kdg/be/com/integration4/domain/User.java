package kdg.be.com.integration4.domain;

import jakarta.persistence.*;
import kdg.be.com.integration4.domain.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "email")
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_role")
    private UserRole userRole;

    @Column(name = "original_id", unique = true, nullable = false)
    private String originalId;

    @Column(name = "banned", nullable = false)
    private boolean banned = false;

    public static User provisionNewUser(String originalId) {
        User user = new User();
        user.setOriginalId(originalId);
        user.setUserRole(UserRole.USER);
        return user;
    }

    public void updateInformation(String email, String fullName) {
        this.setEmail(email);

        if (fullName == null || fullName.isBlank()) {
            this.setFirstName("");
            this.setLastName("");
            return;
        }

        String[] parts = fullName.trim().split("\\s+", 2);
        this.setFirstName(parts[0]);
        this.setLastName(parts.length > 1 ? parts[1] : "");
    }

    public static boolean isEmailValid(String email) {
        return email != null
                && !email.isBlank()
                && (email.endsWith("@student.kdg.be") || email.endsWith("@kdg.be"));
    }
}
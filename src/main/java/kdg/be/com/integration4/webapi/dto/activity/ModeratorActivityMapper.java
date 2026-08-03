package kdg.be.com.integration4.webapi.dto.activity;

import kdg.be.com.integration4.domain.Activity;
import org.springframework.stereotype.Component;

@Component
public class ModeratorActivityMapper {

    public ModeratorActivityDto toModeratorActivityDto(Activity activity) {

        String creatorName = "Unknown user";
        String creatorEmail = "";

        if (activity.getCreator() != null) {
            String firstName = activity.getCreator().getFirstName() == null ? "" : activity.getCreator().getFirstName();
            String lastName = activity.getCreator().getLastName() == null ? "" : activity.getCreator().getLastName();
            String fullName = (firstName + " " + lastName).trim();
            if (!fullName.isBlank()) {
                creatorName = fullName;
            }
            if (activity.getCreator().getEmail() != null) {
                creatorEmail = activity.getCreator().getEmail();
            }
        }

        return new ModeratorActivityDto(
                activity.getId(),
                activity.getTitle(),
                activity.getDescription(),
                activity.getLocationLabel(),
                activity.getStartTime(),
                activity.getEndTime(),
                creatorName,
                creatorEmail,
                activity.isVerified()
        );
    }
}
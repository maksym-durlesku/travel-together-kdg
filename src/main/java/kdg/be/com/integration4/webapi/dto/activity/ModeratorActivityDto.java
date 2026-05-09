package kdg.be.com.integration4.webapi.dto.activity;

import kdg.be.com.integration4.domain.Activity;

import java.time.LocalDateTime;

public record ModeratorActivityDto(
        Long id,
        String title,
        String description,
        String locationLabel,
        LocalDateTime startTime,
        LocalDateTime endTime,
        String creatorName,
        String creatorEmail,
        boolean verified
) {
    public static ModeratorActivityDto fromActivity(Activity activity) {
        String creatorName = "Unknown user";
        String creatorEmail = "";

        if (activity.getCreator() != null) {
            String firstName = activity.getCreator().getFirstName() == null ? "" : activity.getCreator().getFirstName();
            String lastName = activity.getCreator().getLastName() == null ? "" : activity.getCreator().getLastName();
            String fullName = (firstName + " " + lastName).trim();

            creatorName = fullName.isBlank() ? "Unknown user" : fullName;
            creatorEmail = activity.getCreator().getEmail() == null ? "" : activity.getCreator().getEmail();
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
package kdg.be.com.integration4.webapi.dto.activity;

import kdg.be.com.integration4.domain.Activity;

import java.time.LocalDateTime;

public record ActivityDto(
        Long id,
        String title,
        String description,
        LocalDateTime startTime,
        LocalDateTime endTime,
        boolean verified,
        double latitude,
        double longitude,
        String locationLabel
) {

    public static ActivityDto fromActivity(Activity activity) {
        return new ActivityDto(
                activity.getId(),
                activity.getTitle(),
                activity.getDescription(),
                activity.getStartTime(),
                activity.getEndTime(),
                activity.isVerified(),
                activity.getLatitude(),
                activity.getLongitude(),
                activity.getLocationLabel()
        );
    }
}
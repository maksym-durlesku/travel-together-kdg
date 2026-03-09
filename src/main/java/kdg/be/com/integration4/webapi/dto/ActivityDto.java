package kdg.be.com.integration4.webapi.dto;

import kdg.be.com.integration4.domain.Activity;

public record ActivityDto(
        Long id,
        String title,
        String description,
        boolean verified
) {
    public static ActivityDto fromActivity(Activity activity) {
        return new ActivityDto(
                activity.getId(),
                activity.getTitle(),
                activity.getDescription(),
                activity.isVerified()
        );
    }
}
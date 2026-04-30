package kdg.be.com.integration4.controller.viewmodel;

import java.time.LocalDateTime;

public record UpcomingActivityViewModel(
        Long activityId,
        Long travelGroupId,
        String title,
        String location,
        LocalDateTime startTime,
        String transportType
) {
}
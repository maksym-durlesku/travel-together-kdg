package kdg.be.com.integration4.controller.viewmodel;

import java.time.LocalDateTime;

public record FriendActivityViewModel(
        Long friendId,
        String friendName,
        Long activityId,
        String activityTitle,
        Long travelGroupId,
        String transportType,
        LocalDateTime startTime,
        String location,
        boolean alreadyJoined
) {
}
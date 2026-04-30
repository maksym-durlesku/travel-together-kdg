package kdg.be.com.integration4.controller.viewmodel;

public record SuggestedTravelFriendViewModel(
        Long userId,
        String fullName,
        String email,
        Long activityId,
        String activityTitle,
        Long travelGroupId,
        String transportType,
        int matchScore,
        String reason
) {
}
package kdg.be.com.integration4.controller.viewmodel;

import java.util.List;

public record DashboardViewModel(
        String userFullName,
        List<UpcomingActivityViewModel> upcomingActivities,
        List<SuggestedTravelFriendViewModel> suggestedTravelFriends,
        List<FriendActivityViewModel> friendActivities
) {
}
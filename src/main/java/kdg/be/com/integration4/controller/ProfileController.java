package kdg.be.com.integration4.controller;

import kdg.be.com.integration4.domain.Activity;
import kdg.be.com.integration4.domain.TravelGroup;
import kdg.be.com.integration4.domain.TravelGroupMember;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.domain.enums.TransportType;
import kdg.be.com.integration4.service.ActivityService;
import kdg.be.com.integration4.service.FriendService;
import kdg.be.com.integration4.service.TravelGroupService;
import kdg.be.com.integration4.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Controller
public class ProfileController {

    private final UserService userService;
    private final TravelGroupService travelGroupService;
    private final ActivityService activityService;
    private final FriendService friendService;

    public ProfileController(UserService userService,
                             TravelGroupService travelGroupService,
                             ActivityService activityService,
                             FriendService friendService) {
        this.userService = userService;
        this.travelGroupService = travelGroupService;
        this.activityService = activityService;
        this.friendService = friendService;
    }

    @GetMapping("/profile")
    public String profile(Model model) {
        User currentUser = userService.getCurrentUser();
        Long userId = currentUser.getId();

        List<TravelGroupMember> memberships = userService.getCurrentUserTravelGroups();
        boolean hasMemberships = memberships != null && !memberships.isEmpty();

        List<TravelGroup> createdGroups = travelGroupService.getGroupsCreatedByUser(userId);
        List<Activity> createdActivities = activityService.getActivitiesCreatedByUser(userId);

        model.addAttribute("user", currentUser);
        model.addAttribute("memberships", memberships);
        model.addAttribute("hasMemberships", hasMemberships);
        model.addAttribute("createdGroups", createdGroups);
        model.addAttribute("createdActivities", createdActivities);
        model.addAttribute("profileTitle", "My Information");
        model.addAttribute("isOwnProfile", true);

        return "users/profile";
    }

    @GetMapping("/profile/{id}")
    public String profileById(@PathVariable Long id, Model model) {
        User user = userService.getUserById(id);
        User currentUser = userService.getCurrentUser();

        boolean isOwnProfile = currentUser != null && currentUser.getId().equals(user.getId());

        String relationshipStatus = "NONE";
        Long friendId = null;

        if (!isOwnProfile) {
            relationshipStatus = friendService.getRelationshipStatus(id);
            friendId = friendService.getIncomingRequestId(id);
        }

        model.addAttribute("user", user);
        model.addAttribute("relationshipStatus", friendService.getRelationshipStatus(user.getId()));
        model.addAttribute("memberships", List.of());
        model.addAttribute("hasMemberships", false);
        model.addAttribute("profileTitle", isOwnProfile ? "My Information" : "User Profile");
        model.addAttribute("isOwnProfile", isOwnProfile);
        model.addAttribute("relationshipStatus", relationshipStatus);
        model.addAttribute("friendId", friendId);

        return "users/profile";
    }



    public String formatTransportType(TransportType transportType) {
        if (transportType == null) return "";
        return switch (transportType) {
            case WALK -> "Walk";
            case CYCLE -> "Cycle";
            case PUBLIC_TRANSPORT -> "Public transport";
            case CARPOOL -> "Carpool";
        };
    }
}
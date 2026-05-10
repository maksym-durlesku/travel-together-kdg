package kdg.be.com.integration4.webapi;

import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.service.FriendService;
import kdg.be.com.integration4.service.UserAnalyticsService;
import kdg.be.com.integration4.service.UserService;
import kdg.be.com.integration4.webapi.dto.analytics.UserAnalyticsDto;
import kdg.be.com.integration4.webapi.dto.users.UserSearchDto;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserApiController {

    private final UserService userService;
    private final FriendService friendService;
    private final UserAnalyticsService analyticsService;

    public UserApiController(UserService userService,
                             FriendService friendService,
                             UserAnalyticsService analyticsService) {
        this.userService = userService;
        this.friendService = friendService;
        this.analyticsService = analyticsService;
    }

    @GetMapping
    public List<UserSearchDto> search(@RequestParam(required = false) String query) {
        List<User> users = userService.searchUsers(query);
        User currentUser = userService.getCurrentUser();

        return users.stream()
                .filter(user -> currentUser == null
                        || currentUser.getId() == null
                        || !user.getId().equals(currentUser.getId()))
                .map(user -> new UserSearchDto(
                        user.getId(),
                        getFullName(user),
                        user.getEmail(),
                        friendService.getRelationshipStatus(user.getId())
                ))
                .toList();
    }

    @GetMapping("/{id}/analytics")
    public UserAnalyticsDto getUserAnalytics(@PathVariable Long id) {
        return analyticsService.getUserAnalytics(id);
    }

    private String getFullName(User user) {
        String firstName = user.getFirstName() == null ? "" : user.getFirstName();
        String lastName = user.getLastName() == null ? "" : user.getLastName();

        String fullName = (firstName + " " + lastName).trim();

        if (fullName.isBlank()) {
            return user.getEmail() == null ? "Unknown user" : user.getEmail();
        }

        return fullName;
    }
}
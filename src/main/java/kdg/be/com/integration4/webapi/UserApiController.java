package kdg.be.com.integration4.webapi;

import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.service.FriendService;
import kdg.be.com.integration4.service.UserAnalyticsService;
import kdg.be.com.integration4.service.UserService;
import kdg.be.com.integration4.webapi.dto.analytics.UserAnalyticsDto;
import kdg.be.com.integration4.webapi.dto.users.UserMapper;
import kdg.be.com.integration4.webapi.dto.users.UserSearchDto;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserApiController {

    private final UserService userService;
    private final FriendService friendService;
    private final UserAnalyticsService analyticsService;
    private final UserMapper userMapper;

    public UserApiController(UserService userService,
                             FriendService friendService,
                             UserAnalyticsService analyticsService,
                             UserMapper userMapper) {
        this.userService = userService;
        this.friendService = friendService;
        this.analyticsService = analyticsService;
        this.userMapper = userMapper;
    }

    @GetMapping
    public List<UserSearchDto> search(@RequestParam(required = false) String query) {

        List<User> users = userService.searchUsers(query);
        User currentUser = userService.getCurrentUser();

        Map<Long, String> relationshipStatuses = friendService.getRelationshipStatuses();

        return users.stream()
                .filter(user -> currentUser == null
                        || currentUser.getId() == null
                        || !user.getId().equals(currentUser.getId()))
                .map(user -> userMapper.toDto(
                        user,
                        relationshipStatuses.getOrDefault(user.getId(), "NONE")
                ))
                .toList();
    }

    @GetMapping("/{id}/analytics")
    public UserAnalyticsDto getUserAnalytics(@PathVariable Long id) {
        return analyticsService.getUserAnalytics(id);
    }
}
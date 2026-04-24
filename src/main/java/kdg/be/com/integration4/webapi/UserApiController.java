package kdg.be.com.integration4.webapi;

import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.service.FriendService;
import kdg.be.com.integration4.service.UserService;
import kdg.be.com.integration4.webapi.dto.users.UserSearchDto;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserApiController {

    private final UserService userService;
    private final FriendService friendService;

    public UserApiController(UserService userService, FriendService friendService) {
        this.userService = userService;
        this.friendService = friendService;
    }

    @GetMapping
    public List<UserSearchDto> search(@RequestParam(required = false) String query) {
        List<User> users = userService.searchUsers(query);
        User currentUser = userService.getCurrentUser();

        return users.stream()
                .filter(u -> !u.getId().equals(currentUser.getId()))
                .map(u -> new UserSearchDto(
                        u.getId(),
                        u.getFirstName() + " " + u.getLastName(),
                        u.getEmail(),
                        friendService.getRelationshipStatus(u.getId())
                ))
                .toList();
    }
}
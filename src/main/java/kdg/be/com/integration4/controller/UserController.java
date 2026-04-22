package kdg.be.com.integration4.controller;

import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.service.FriendService;
import kdg.be.com.integration4.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/users")
public class UserController {

    private final UserService userService;
    private final FriendService friendService;

    public UserController(UserService userService, FriendService friendService) {
        this.userService = userService;
        this.friendService = friendService;
    }

    @GetMapping
    public String usersPage(@RequestParam(required = false) String query,
                            Model model) {

        List<User> users = userService.searchUsers(query);
        User currentUser = userService.getCurrentUser();

        users = users.stream()
                .filter(u -> !u.getId().equals(currentUser.getId()))
                .toList();

        Map<Long, String> relationshipStatuses = users.stream()
                .collect(Collectors.toMap(
                        User::getId,
                        user -> friendService.getRelationshipStatus(user.getId())
                ));

        model.addAttribute("users", users);
        model.addAttribute("relationshipStatuses", relationshipStatuses);
        model.addAttribute("query", query);

        return "users/users";
    }
}
package kdg.be.com.integration4.controller;

import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String usersPage(@RequestParam(required = false) String query,
                            Model model) {

        List<User> users = userService.searchUsers(query);

        model.addAttribute("users", users);
        model.addAttribute("query", query);

        return "users/users";
    }
}
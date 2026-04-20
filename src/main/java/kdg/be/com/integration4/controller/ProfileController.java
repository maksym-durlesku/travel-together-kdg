package kdg.be.com.integration4.controller;

import kdg.be.com.integration4.domain.TravelGroupMember;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.domain.enums.TransportType;
import kdg.be.com.integration4.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Controller
public class ProfileController {

    private final UserService userService;

    public ProfileController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/profile")
    public String profile(Model model) {
        User currentUser = userService.getCurrentUser();
        List<TravelGroupMember> memberships = userService.getCurrentUserTravelGroups();

        boolean hasMemberships = memberships != null && !memberships.isEmpty();

        model.addAttribute("user", currentUser);
        model.addAttribute("memberships", memberships);
        model.addAttribute("hasMemberships", hasMemberships);
        model.addAttribute("profileTitle", "My Information");
        model.addAttribute("isOwnProfile", true);

        return "profile";
    }

    @GetMapping("/profile/{id}")
    public String profileById(@PathVariable Long id, Model model) {
        User user = userService.getUserById(id);
        User currentUser = userService.getCurrentUser();

        boolean isOwnProfile = currentUser != null && currentUser.getId().equals(user.getId());

        model.addAttribute("user", user);
        model.addAttribute("memberships", List.of());
        model.addAttribute("hasMemberships", false);
        model.addAttribute("profileTitle", isOwnProfile ? "My Information" : "User Profile");
        model.addAttribute("isOwnProfile", isOwnProfile);

        return "profile";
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
package kdg.be.com.integration4.controller;

import kdg.be.com.integration4.domain.TravelGroupMember;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.domain.enums.TransportType;
import kdg.be.com.integration4.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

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
package kdg.be.com.integration4.controller;

import kdg.be.com.integration4.service.TravelGroupService;
import kdg.be.com.integration4.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/travel-groups")
public class TravelGroupController {

    private final TravelGroupService travelGroupService;
    private final UserService userService;

    public TravelGroupController(TravelGroupService travelGroupService,
                                 UserService userService) {
        this.travelGroupService = travelGroupService;
        this.userService = userService;
    }

    @GetMapping
    public String getAllTravelGroups(Model model) {
        var travelGroups = travelGroupService.getAllTravelGroups();
        model.addAttribute("travelGroups", travelGroups);
        model.addAttribute("hasTravelGroups", !travelGroups.isEmpty());
        return "travel-groups";
    }

    @GetMapping("/{id}")
    public String getTravelGroup(@PathVariable Long id, Model model) {
        model.addAttribute("travelGroup", travelGroupService.getTravelGroupById(id));
        model.addAttribute("users", userService.getAllUsers());
        return "travel-group-details";
    }

    @PostMapping("/{id}/delete")
    public String deleteTravelGroup(@PathVariable Long id) {
        travelGroupService.deleteTravelGroup(id);
        return "redirect:/travel-groups";
    }
}
package kdg.be.com.integration4.controller;

import kdg.be.com.integration4.domain.TravelGroup;
import kdg.be.com.integration4.service.TravelGroupService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/travel-groups")
public class TravelGroupController {

    private final TravelGroupService travelGroupService;

    public TravelGroupController(TravelGroupService travelGroupService) {
        this.travelGroupService = travelGroupService;
    }

    @GetMapping
    public String getAllTravelGroups(Model model) {
        model.addAttribute("travelGroups", travelGroupService.getAllTravelGroups());
        return "travel-groups";
    }

//    @PostMapping("/create")
//    public String createTravelGroup(Model model) {
//        model.addAttribute("travelGroup", new TravelGroup());
//        return "create-travel-group";
//    }

    @GetMapping("/{id}")
    public String getTravelGroup(@PathVariable Long id, Model model) {
        model.addAttribute("travelGroup", travelGroupService.getTravelGroupById(id));
        return "travel-group-details";
    }
}
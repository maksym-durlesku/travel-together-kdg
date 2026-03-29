package kdg.be.com.integration4.controller;

import kdg.be.com.integration4.domain.enums.TransportType;
import kdg.be.com.integration4.service.ActivityService;
import kdg.be.com.integration4.service.TravelGroupService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/travel-groups")
public class TravelGroupController {

    private final TravelGroupService travelGroupService;
    private final ActivityService activityService;

    public TravelGroupController(TravelGroupService travelGroupService,
                                 ActivityService activityService) {
        this.travelGroupService = travelGroupService;
        this.activityService = activityService;
    }

    @GetMapping
    public String getAllTravelGroups(Model model) {
        model.addAttribute("travelGroups", travelGroupService.getAllTravelGroups());
        model.addAttribute("transportType", TransportType.values());
        return "travel-groups";
    }

    @GetMapping("/create")
    public String showCreateTravelGroupPage(Model model) {
        model.addAttribute("activities", activityService.getAllActivities());
        model.addAttribute("transportType", TransportType.values());
        return "travel-group-create";
    }

    @GetMapping("/{id}")
    public String getTravelGroup(@PathVariable Long id, Model model) {
        var travelGroup = travelGroupService.getTravelGroupById(id);
        var members = travelGroupService.getMembers(id);

        model.addAttribute("travelGroupId", travelGroup.getId());
        model.addAttribute("transportTypeLabel", formatTransportType(travelGroup.getTransportType()));
        model.addAttribute("createdAtDisplay", travelGroup.getCreatedAt().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        model.addAttribute("memberCount", members.size());
        model.addAttribute("activityTitle", travelGroup.getActivity() != null ? travelGroup.getActivity().getTitle() : null);
        model.addAttribute("activityId", travelGroup.getActivity() != null ? travelGroup.getActivity().getId() : null);
        model.addAttribute("memberNames", members.stream()
                .map(member -> member.getUser().getFirstName() + " " + member.getUser().getLastName())
                .toList());
        model.addAttribute("isMember", travelGroupService.isCurrentUserMember(id));

        return "travel-group-details";
    }

    private String formatTransportType(TransportType transportType) {
        if (transportType == null) return "";
        return switch (transportType) {
            case WALK -> "Walk";
            case CYCLE -> "Cycle";
            case PUBLIC_TRANSPORT -> "Public Transport";
            case CARPOOL -> "Carpool";
        };
    }
}
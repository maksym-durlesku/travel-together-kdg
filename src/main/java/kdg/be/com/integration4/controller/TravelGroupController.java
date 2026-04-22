package kdg.be.com.integration4.controller;

import kdg.be.com.integration4.domain.TravelGroup;
import kdg.be.com.integration4.domain.TravelGroupMember;
import kdg.be.com.integration4.domain.enums.TransportType;
import kdg.be.com.integration4.security.AuthenticatedUserService;
import kdg.be.com.integration4.service.ActivityService;
import kdg.be.com.integration4.service.TravelGroupMessageService;
import kdg.be.com.integration4.service.TravelGroupService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/travel-groups")
public class TravelGroupController {

    private final TravelGroupService travelGroupService;
    private final ActivityService activityService;
    private final AuthenticatedUserService authenticatedUserService;
    private final TravelGroupMessageService messageService;

    public TravelGroupController(TravelGroupService travelGroupService,
                                 ActivityService activityService,
                                 AuthenticatedUserService authenticatedUserService,
                                 TravelGroupMessageService messageService) {
        this.travelGroupService = travelGroupService;
        this.activityService = activityService;
        this.authenticatedUserService = authenticatedUserService;
        this.messageService = messageService;
    }

    @GetMapping
    public String getAllTravelGroups(Model model) {
        Long currentUserId = authenticatedUserService.getCurrentCustomUser().getUserId();
        model.addAttribute("groups", travelGroupService.getAllTravelGroups());
        model.addAttribute("currentUserId", currentUserId);
        return "travel-groups/travel-groups";
    }

    @GetMapping("/create")
    public String showCreateTravelGroupPage(Model model) {
        model.addAttribute("activities", activityService.getAllActivities());
        model.addAttribute("transportType", TransportType.values());
        return "travel-groups/travel-group-create";
    }

    @GetMapping("/{id}")
    public String getTravelGroup(@PathVariable Long id, Model model) {
        TravelGroup travelGroup = travelGroupService.getTravelGroupById(id);
        List<TravelGroupMember> members = travelGroupService.getMembers(id);

        Long currentUserId = authenticatedUserService.getCurrentCustomUser().getUserId();
        boolean canModify = travelGroupService.canModify(currentUserId, id);

        model.addAttribute("travelGroupId", travelGroup.getId());
        model.addAttribute("transportTypeLabel", formatTransportType(travelGroup.getTransportType()));
        model.addAttribute("createdAtDisplay", travelGroup.getCreatedAt().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        model.addAttribute("memberCount", members.size());
        model.addAttribute("activityTitle", travelGroup.getActivity() != null ? travelGroup.getActivity().getTitle() : null);
        model.addAttribute("activityId", travelGroup.getActivity() != null ? travelGroup.getActivity().getId() : null);
        model.addAttribute("members", members);

        boolean isMember = travelGroupService.isCurrentUserMember(id);
        model.addAttribute("isMember", isMember);

        model.addAttribute("canModify", canModify);

        if (isMember) {
            model.addAttribute("messages", messageService.getMessages(id));
        }

        model.addAttribute("currentUserId",
                authenticatedUserService.getCurrentCustomUser().getUserId());

        return "travel-groups/travel-group-details";
    }

    @PostMapping("/{id}/messages")
    public String sendMessage(@PathVariable Long id,
                              @RequestParam String content) {

        messageService.sendMessage(id, content);

        return "redirect:/travel-groups/" + id + "/chat";
    }

    @GetMapping("/{id}/chat")
    public String getTravelGroupChat(@PathVariable Long id, Model model) {
        boolean isMember = travelGroupService.isCurrentUserMember(id);

        if (!isMember) {
            return "redirect:/travel-groups/" + id;
        }

        model.addAttribute("travelGroupId", id);
        model.addAttribute("messages", messageService.getMessages(id));
        model.addAttribute("currentUserId", authenticatedUserService.getCurrentCustomUser().getUserId());

        return "travel-groups/travel-group-chat";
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
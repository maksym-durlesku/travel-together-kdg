package kdg.be.com.integration4.controller;

import kdg.be.com.integration4.controller.viewmodel.TravelGroupViewModel;
import kdg.be.com.integration4.domain.Route;
import kdg.be.com.integration4.domain.TravelGroup;
import kdg.be.com.integration4.domain.TravelGroupMember;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.domain.enums.TransportType;
import kdg.be.com.integration4.domain.enums.UserRole;
import kdg.be.com.integration4.security.AuthenticatedUserService;
import kdg.be.com.integration4.security.AuthorizationService;
import kdg.be.com.integration4.service.ActivityService;
import kdg.be.com.integration4.service.RouteService;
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
    private final RouteService routeService;
    private final AuthorizationService authorizationService;

    public TravelGroupController(TravelGroupService travelGroupService,
                                 ActivityService activityService,
                                 AuthenticatedUserService authenticatedUserService,
                                 TravelGroupMessageService messageService,
                                 RouteService routeService, AuthorizationService authorizationService) {

        this.travelGroupService = travelGroupService;
        this.activityService = activityService;
        this.authenticatedUserService = authenticatedUserService;
        this.messageService = messageService;
        this.routeService = routeService;
        this.authorizationService = authorizationService;
    }

    @GetMapping
    public String getAllTravelGroups(@RequestParam(required = false) String search,
                                     @RequestParam(defaultValue = "ALL") String transportType,
                                     @RequestParam(defaultValue = "false") boolean mine,
                                     @RequestParam(defaultValue = "false") boolean joined,
                                     Model model) {

        User currentUser = authenticatedUserService.getCurrentUser();
        Long currentUserId = currentUser.getId();

        List<TravelGroup> groups = travelGroupService.getFilteredTravelGroups(
                search,
                transportType,
                mine,
                joined,
                currentUserId
        );

        List<TravelGroupViewModel> groupViewModels = groups.stream()
                .map(group -> new TravelGroupViewModel(
                        group,
                        currentUser.getUserRole() == UserRole.SUPER_ADMIN
                                || currentUser.getUserRole() == UserRole.ADMIN
                                || (group.getCreator() != null
                                && group.getCreator().getId() != null
                                && group.getCreator().getId().equals(currentUser.getId()))
                ))
                .toList();

        model.addAttribute("groups", groupViewModels);
        model.addAttribute("currentUserId", currentUserId);
        model.addAttribute("search", search == null ? "" : search);
        model.addAttribute("transportTypeFilter", transportType);
        model.addAttribute("mine", mine);
        model.addAttribute("joined", joined);
        model.addAttribute("transportTypes", TransportType.values());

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

        Route route = null;

        if (travelGroup.getRoute() != null) {
            route = routeService.getRouteById(
                    travelGroup.getRoute().getId()
            );
        }

        if (route != null) {
            addRouteAttributes(model, route);
        }

        Long currentUserId = authenticatedUserService
                .getCurrentCustomUser()
                .getUserId();

        boolean canModify =
                authorizationService.canModifyTravelGroup(currentUserId, id);

        model.addAttribute("travelGroupId", travelGroup.getId());
        model.addAttribute("transportType", travelGroup.getTransportType());
        model.addAttribute("transportTypes", TransportType.values());

        model.addAttribute(
                "transportTypeLabel",
                formatTransportType(travelGroup.getTransportType())
        );

        model.addAttribute(
                "createdAtDisplay",
                travelGroup.getCreatedAt()
                        .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
        );

        model.addAttribute("memberCount", members.size());

        model.addAttribute(
                "activityTitle",
                travelGroup.getActivity() != null
                        ? travelGroup.getActivity().getTitle()
                        : null
        );

        model.addAttribute(
                "activityId",
                travelGroup.getActivity() != null
                        ? travelGroup.getActivity().getId()
                        : null
        );

        model.addAttribute("activities", activityService.getAllActivities());
        model.addAttribute("members", members);

        boolean isMember = travelGroupService.isCurrentUserMember(id);

        model.addAttribute("isMember", isMember);
        model.addAttribute("canModify", canModify);

        if (isMember) {
            model.addAttribute(
                    "messages",
                    messageService.getMessages(id)
            );
        }

        model.addAttribute("currentUserId", currentUserId);

        return "travel-groups/travel-group-details";
    }

    @GetMapping("/{id}/chat")
    public String getTravelGroupChat(@PathVariable Long id, Model model) {

        boolean isMember =
                travelGroupService.isCurrentUserMember(id);

        if (!isMember) {
            return "redirect:/travel-groups/" + id;
        }

        model.addAttribute("travelGroupId", id);

        model.addAttribute(
                "messages",
                messageService.getMessages(id)
        );

        User currentUser = authenticatedUserService.getCurrentUser();

        model.addAttribute(
                "currentUserId",
                currentUser.getId()
        );

        return "travel-groups/travel-group-chat";
    }

    private void addRouteAttributes(Model model,
                                    Route route) {

        model.addAttribute("fromLat", route.getFromLat());
        model.addAttribute("fromLon", route.getFromLon());

        model.addAttribute("toLat", route.getToLat());
        model.addAttribute("toLon", route.getToLon());

        model.addAttribute("distanceKm", route.getDistanceKm());
        model.addAttribute("savedEmissionKg", route.getSavedEmissionKg());

        model.addAttribute(
                "encodedPolyline",
                route.getEncodedPolyline()
        );

        model.addAttribute(
                "duration",
                route.getDuration()
        );

        model.addAttribute(
                "transitSteps",
                route.getTransitSteps()
        );

        model.addAttribute(
                "fromLocation",
                route.getLocationList() != null
                        && !route.getLocationList().isEmpty()
                        ? route.getLocationList().get(0)
                        : "Unknown"
        );

        model.addAttribute(
                "toLocation",
                route.getLocationList() != null
                        && route.getLocationList().size() > 1
                        ? route.getLocationList().get(1)
                        : "Unknown"
        );
    }

    private String formatTransportType(TransportType transportType) {

        if (transportType == null) {
            return "";
        }

        return switch (transportType) {
            case WALK -> "Walk";
            case CYCLE -> "Cycle";
            case PUBLIC_TRANSPORT -> "Public Transport";
            case CARPOOL -> "Carpool";
        };
    }
}
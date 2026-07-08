package kdg.be.com.integration4.controller;

import kdg.be.com.integration4.controller.mapper.ActivityDetailsMapper;
import kdg.be.com.integration4.controller.viewmodel.ActivityDetailsViewModel;
import kdg.be.com.integration4.controller.viewmodel.ActivityViewModel;
import kdg.be.com.integration4.domain.Activity;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.domain.enums.ActivityTimeFilter;
import kdg.be.com.integration4.domain.enums.ActivityVerificationFilter;
import kdg.be.com.integration4.domain.enums.UserRole;
import kdg.be.com.integration4.security.AuthenticatedUserService;
import kdg.be.com.integration4.security.AuthorizationService;
import kdg.be.com.integration4.service.ActivityService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/activities")
public class ActivityController {

    private final ActivityService activityService;
    private final ActivityDetailsMapper activityDetailsMapper;
    private final AuthenticatedUserService authenticatedUserService;
    private final AuthorizationService authorizationService;

    public ActivityController(ActivityService activityService,
                              ActivityDetailsMapper activityDetailsMapper,
                              AuthenticatedUserService authenticatedUserService, AuthorizationService authorizationService) {
        this.activityService = activityService;
        this.activityDetailsMapper = activityDetailsMapper;
        this.authenticatedUserService = authenticatedUserService;
        this.authorizationService = authorizationService;
    }

    @GetMapping
    public String getAllActivities(@RequestParam(required = false) String search,
                                   @RequestParam(defaultValue = "ALL") ActivityVerificationFilter verification,
                                   @RequestParam(defaultValue = "ALL") ActivityTimeFilter time,
                                   @RequestParam(defaultValue = "false") boolean mine,
                                   Model model) {

        User currentUser = authenticatedUserService.getCurrentUser();

        List<Activity> activities = activityService.getFilteredActivities(
                search,
                verification,
                time,
                mine,
                currentUser.getId()
        );

        boolean isPrivileged = currentUser.getUserRole() == UserRole.ADMIN
                || currentUser.getUserRole() == UserRole.SUPER_ADMIN
                || currentUser.getUserRole() == UserRole.MODERATOR;

        List<ActivityViewModel> activityViews = activities.stream()
                .map(a -> new ActivityViewModel(
                        a,
                        isPrivileged || (a.getCreator() != null && a.getCreator().getId().equals(currentUser.getId()))
                ))
                .toList();

        model.addAttribute("activities", activityViews);

        model.addAttribute("search", search == null ? "" : search);
        model.addAttribute("verification", verification.name());
        model.addAttribute("time", time.name());
        model.addAttribute("mine", mine);

        return "activity/activities";
    }

    @GetMapping("/create")
    public String showCreateActivityPage(Model model) {
        return "activity/activity-create";
    }

    @GetMapping("/map")
    public String showMap(Model model) {
        model.addAttribute("activities", activityService.getAllActivities());
        return "activity/activity-map";
    }

    @GetMapping("/{id}")
    public String getActivity(@PathVariable Long id, Model model) {
        Activity activity = activityService.getActivityById(id);
        ActivityDetailsViewModel activityVm = activityDetailsMapper.toViewModel(activity);

        Long currentUserId = authenticatedUserService.getCurrentCustomUser().getUserId();
        boolean canModify = authorizationService.canUpdateActivity(currentUserId, id);
        activityVm.setCanModify(canModify);

        model.addAttribute("activity", activityVm);
        model.addAttribute("locationX", activity.getLatitude());
        model.addAttribute("locationY", activity.getLongitude());

        return "activity/activity-details";
    }
}
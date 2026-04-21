package kdg.be.com.integration4.controller;

import kdg.be.com.integration4.controller.mapper.ActivityDetailsMapper;
import kdg.be.com.integration4.controller.viewmodel.ActivityDetailsViewModel;
import kdg.be.com.integration4.domain.Activity;
import kdg.be.com.integration4.security.AuthenticatedUserService;
import kdg.be.com.integration4.service.ActivityService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/activities")
public class ActivityController {

    private final ActivityService activityService;
    private final ActivityDetailsMapper activityDetailsMapper;
    private final AuthenticatedUserService authenticatedUserService;

    public ActivityController(ActivityService activityService,
                              ActivityDetailsMapper activityDetailsMapper,
                              AuthenticatedUserService authenticatedUserService) {
        this.activityService = activityService;
        this.activityDetailsMapper = activityDetailsMapper;
        this.authenticatedUserService = authenticatedUserService;
    }

    @GetMapping
    public String getAllActivities(Model model) {
        model.addAttribute("activities", activityService.getAllActivities());
        return "activity/activities";
    }

    @GetMapping("/map")
    public String showMap(Model model) {
        model.addAttribute("activities", activityService.getAllActivities());
        return "activity/activity-map";
    }

    @GetMapping("/create")
    public String showCreateActivityPage(Model model) {
        return "activity/activity-create";
    }

    @GetMapping("/{id}")
    public String getActivity(@PathVariable Long id, Model model) {
        Activity activity = activityService.getActivityById(id);
        ActivityDetailsViewModel activityVm = activityDetailsMapper.toViewModel(activity);

        Long currentUserId = authenticatedUserService.getCurrentCustomUser().getUserId();
        boolean canModify = activityService.canModify(currentUserId, id);
        activityVm.setCanModify(canModify);

        model.addAttribute("activity", activityVm);
        model.addAttribute("locationX", activity.getLatitude());
        model.addAttribute("locationY", activity.getLongitude());

        return "activity/activity-details";
    }
}
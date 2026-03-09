package kdg.be.com.integration4.controller;

import kdg.be.com.integration4.controller.mapper.ActivityDetailsMapper;
import kdg.be.com.integration4.controller.viewmodel.ActivityDetailsViewModel;
import kdg.be.com.integration4.domain.Activity;
import kdg.be.com.integration4.service.ActivityService;
import kdg.be.com.integration4.service.LocationService;
import kdg.be.com.integration4.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/activities")
public class ActivityController {

    private final ActivityService activityService;
    private final UserService userService;
    private final LocationService locationService;
    private final ActivityDetailsMapper activityDetailsMapper;

    public ActivityController(ActivityService activityService,
                              UserService userService,
                              LocationService locationService,
                              ActivityDetailsMapper activityDetailsMapper) {
        this.activityService = activityService;
        this.userService = userService;
        this.locationService = locationService;
        this.activityDetailsMapper = activityDetailsMapper;
    }

    @GetMapping
    public String getAllActivities(Model model) {
        model.addAttribute("activities", activityService.getAllActivities());
        return "activities";
    }

    @GetMapping("/create")
    public String showCreateActivityPage(Model model) {
        model.addAttribute("locations", locationService.getAllLocations());
        model.addAttribute("users", userService.getAllUsers());
        return "activity-create";
    }

    @GetMapping("/{id}")
    public String getActivity(@PathVariable Long id, Model model) {
        Activity activity = activityService.getActivityById(id);
        ActivityDetailsViewModel activityVm = activityDetailsMapper.toViewModel(activity);

        model.addAttribute("activity", activityVm);
        model.addAttribute("locations", locationService.getAllLocations());

        return "activity-details";
    }
}
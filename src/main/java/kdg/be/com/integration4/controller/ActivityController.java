package kdg.be.com.integration4.controller;

import kdg.be.com.integration4.domain.Activity;
import kdg.be.com.integration4.service.ActivityService;
import kdg.be.com.integration4.service.LocationService;
import kdg.be.com.integration4.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/activities")
public class ActivityController {

    private final ActivityService activityService;
    private final UserService userService;
    private final LocationService locationService;

    public ActivityController(ActivityService activityService,
                              UserService userService,
                              LocationService locationService) {
        this.activityService = activityService;
        this.userService = userService;
        this.locationService = locationService;
    }

    @GetMapping
    public String getAllActivities(Model model) {
        var activities = activityService.getAllActivities();
        model.addAttribute("activities", activities);
        model.addAttribute("hasActivities", !activities.isEmpty());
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

        Long selectedLocationId = null;
        if (activity.getLocation() != null) {
            selectedLocationId = activity.getLocation().getId();
        }

        model.addAttribute("activity", activity);
        model.addAttribute("locations", locationService.getAllLocations());
        model.addAttribute("locationDisplay", activityService.getLocationDisplay(activity));
        model.addAttribute("creatorDisplay", activityService.getCreatorDisplay(activity));
        model.addAttribute("startTimeValue", activityService.getDateTimeInputValue(activity.getStartTime()));
        model.addAttribute("endTimeValue", activityService.getDateTimeInputValue(activity.getEndTime()));
        model.addAttribute("selectedLocationId", selectedLocationId);

        return "activity-details";
    }

    @PostMapping("/create")
    public String createActivity(@RequestParam String title,
                                 @RequestParam String description,
                                 @RequestParam Long locationId,
                                 @RequestParam LocalDateTime startTime,
                                 @RequestParam LocalDateTime endTime,
                                 @RequestParam(required = false, defaultValue = "false") boolean verified,
                                 @RequestParam Long creatorId) {

        activityService.createActivity(
                title,
                description,
                locationId,
                startTime,
                endTime,
                verified,
                LocalDateTime.now(),
                creatorId
        );

        return "redirect:/activities";
    }

    @PostMapping("/{id}/update")
    public String updateActivity(@PathVariable Long id,
                                 @RequestParam String title,
                                 @RequestParam String description,
                                 @RequestParam Long locationId,
                                 @RequestParam LocalDateTime startTime,
                                 @RequestParam LocalDateTime endTime,
                                 @RequestParam(required = false, defaultValue = "false") boolean verified) {

        activityService.updateActivity(
                id,
                title,
                description,
                locationId,
                startTime,
                endTime,
                verified
        );

        return "redirect:/activities/" + id;
    }

    @PostMapping("/{id}/delete")
    public String deleteActivity(@PathVariable Long id) {
        activityService.deleteActivity(id);
        return "redirect:/activities";
    }
}
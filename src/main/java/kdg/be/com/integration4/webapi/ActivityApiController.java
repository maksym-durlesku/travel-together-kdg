package kdg.be.com.integration4.webapi;

import jakarta.validation.Valid;
import kdg.be.com.integration4.domain.Activity;
import kdg.be.com.integration4.security.AuthenticatedUserService;
import kdg.be.com.integration4.service.ActivityService;
import kdg.be.com.integration4.webapi.dto.activity.ActivityDto;
import kdg.be.com.integration4.webapi.dto.activity.AddActivityDto;
import kdg.be.com.integration4.webapi.dto.activity.UpdateActivityDto;
import kdg.be.com.integration4.webapi.dto.activity.VerifyDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/activities")
public class ActivityApiController {

    private final ActivityService activityService;
    private final AuthenticatedUserService authenticatedUserService;

    public ActivityApiController(ActivityService activityService,
                                 AuthenticatedUserService authenticatedUserService) {
        this.activityService = activityService;
        this.authenticatedUserService = authenticatedUserService;
    }

    @GetMapping
    public ResponseEntity<List<ActivityDto>> getAllActivities() {
        List<Activity> activities = activityService.getAllActivities();

        if (activities.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        List<ActivityDto> dtos = activities.stream()
                .map(ActivityDto::fromActivity)
                .toList();

        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/filter")
    public ResponseEntity<List<ActivityDto>> filterActivities(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "ALL") String verification,
            @RequestParam(defaultValue = "ALL") String time,
            @RequestParam(defaultValue = "false") boolean mine
    ) {

        Long currentUserId = authenticatedUserService
                .getCurrentCustomUser()
                .getUserId();

        List<ActivityDto> activities = activityService
                .getFilteredActivities(
                        search,
                        verification,
                        time,
                        mine,
                        currentUserId
                )
                .stream()
                .map(ActivityDto::fromActivity)
                .toList();

        return ResponseEntity.ok(activities);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteActivity(@PathVariable Long id) {
        activityService.deleteActivity(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping
    public ResponseEntity<ActivityDto> createActivity(@RequestBody @Valid AddActivityDto dto) {

        try {

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ActivityDto.fromActivity(
                            activityService.createActivity(
                                    dto.title(),
                                    dto.description(),
                                    dto.location().getLatitude(),
                                    dto.location().getLongitude(),
                                    dto.location().getLabel(),
                                    dto.startTime(),
                                    dto.endTime(),
                                    dto.verified()
                            )
                    ));

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ActivityDto> updateActivity(@PathVariable Long id,
                                                      @RequestBody @Valid UpdateActivityDto dto) {

        Activity updatedActivity = activityService.updateActivity(
                id,
                dto.title(),
                dto.description(),
                dto.location().getLatitude(),
                dto.location().getLongitude(),
                dto.location().getLabel(),
                dto.startTime(),
                dto.endTime(),
                dto.verified()
        );

        return ResponseEntity.ok(ActivityDto.fromActivity(updatedActivity));
    }

    @PatchMapping("/{id}/verify")
    @PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<Void> verifyActivity(@PathVariable Long id,
                                               @RequestBody @Valid VerifyDto dto) {

        activityService.updateVerified(id, dto.verified());

        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{id}/own")
    public ResponseEntity<ActivityDto> updateOwnActivity(@PathVariable Long id,
                                                         @RequestBody @Valid UpdateActivityDto dto) {

        Activity updatedActivity = activityService.updateOwnActivity(
                id,
                dto.title(),
                dto.description(),
                dto.location().getLatitude(),
                dto.location().getLongitude(),
                dto.location().getLabel(),
                dto.startTime(),
                dto.endTime()
        );

        return ResponseEntity.ok(ActivityDto.fromActivity(updatedActivity));
    }
}
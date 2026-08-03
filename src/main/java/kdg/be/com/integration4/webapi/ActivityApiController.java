package kdg.be.com.integration4.webapi;

import jakarta.validation.Valid;
import kdg.be.com.integration4.domain.Activity;
import kdg.be.com.integration4.domain.enums.ActivityTimeFilter;
import kdg.be.com.integration4.domain.enums.ActivityVerificationFilter;
import kdg.be.com.integration4.security.AuthenticatedUserService;
import kdg.be.com.integration4.service.ActivityService;
import kdg.be.com.integration4.webapi.dto.activity.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/activities")
public class ActivityApiController {

    private final ActivityService activityService;
    private final AuthenticatedUserService authenticatedUserService;
    private final ActivityMapper activityMapper;

    public ActivityApiController(ActivityService activityService,
                                 AuthenticatedUserService authenticatedUserService,
                                 ActivityMapper activityMapper) {
        this.activityService = activityService;
        this.authenticatedUserService = authenticatedUserService;
        this.activityMapper = activityMapper;
    }

    @GetMapping
    public ResponseEntity<List<ActivityDto>> getAllActivities() {

        List<ActivityDto> activities = activityService.getAllActivities()
                .stream()
                .map(activityMapper::toActivityDto)
                .toList();

        if (activities.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(activities);
    }

    @GetMapping("/filter")
    public ResponseEntity<List<ActivityDto>> filterActivities(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "ALL") ActivityVerificationFilter verification,
            @RequestParam(defaultValue = "ALL") ActivityTimeFilter time,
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
                .map(activityMapper::toActivityDto)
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
         return ResponseEntity.status(HttpStatus.CREATED)
            .body(activityMapper.toActivityDto(
                    activityService.createActivity(
                            dto.title(),
                            dto.description(),
                            dto.location().latitude(),
                            dto.location().longitude(),
                            dto.location().label(),
                            dto.startTime(),
                            dto.endTime(),
                            dto.verified()
                    )
            ));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ActivityDto> updateActivity(@PathVariable Long id,
                                                      @RequestBody @Valid UpdateActivityDto dto) {

        Activity updatedActivity = activityService.updateActivity(
                id,
                dto.title(),
                dto.description(),
                dto.location().latitude(),
                dto.location().longitude(),
                dto.location().label(),
                dto.startTime(),
                dto.endTime(),
                dto.verified()
        );

        return ResponseEntity.ok(activityMapper.toActivityDto(updatedActivity));
    }

    @PatchMapping("/{id}/verify")
    public ResponseEntity<Void> verifyActivity(@PathVariable Long id,
                                               @RequestBody @Valid VerifyDto dto) {

        activityService.updateVerified(id, dto.verified());

        return ResponseEntity.ok().build();
    }
}
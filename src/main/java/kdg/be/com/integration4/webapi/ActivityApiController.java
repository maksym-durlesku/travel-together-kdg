package kdg.be.com.integration4.webapi;

import jakarta.validation.Valid;
import kdg.be.com.integration4.domain.Activity;
import kdg.be.com.integration4.security.TemporaryUserConstantsUntilWeAddSSO;
import kdg.be.com.integration4.service.ActivityService;
import kdg.be.com.integration4.webapi.dto.ActivityDto;
import kdg.be.com.integration4.webapi.dto.AddActivityDto;
import kdg.be.com.integration4.webapi.dto.UpdateActivityDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/activities")
public class ActivityApiController {

    private final ActivityService activityService;

    public ActivityApiController(ActivityService activityService) {
        this.activityService = activityService;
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
                            activityService.createActivity(dto.title(), dto.description(), dto.location().getLatitude(), dto.location().getLongitude(), dto.location().getLabel(), dto.startTime(), dto.endTime(), dto.verified(), dto.startTime())));
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }

    @PatchMapping("/{id}")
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
}
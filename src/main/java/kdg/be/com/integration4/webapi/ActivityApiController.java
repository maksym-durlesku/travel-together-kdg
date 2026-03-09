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

@RestController
@RequestMapping("/api/activities")
public class ActivityApiController {

    private final ActivityService activityService;

    public ActivityApiController(ActivityService activityService) {
        this.activityService = activityService;
    }

    @PostMapping
    public ResponseEntity<ActivityDto> addActivity(@RequestBody @Valid AddActivityDto dto) {
        String originalUserId = TemporaryUserConstantsUntilWeAddSSO.ORIGINAL_USER_ID;

        Activity saved = activityService.createActivity(
                dto.title(),
                dto.description(),
                dto.locationId(),
                dto.startTime(),
                dto.endTime(),
                dto.verified(),
                LocalDateTime.now(),
                originalUserId
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ActivityDto.fromActivity(saved));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteActivity(@PathVariable Long id) {
        activityService.deleteActivity(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ActivityDto> updateActivity(@PathVariable Long id,
                                                      @RequestBody @Valid UpdateActivityDto dto) {
        Activity updatedActivity = activityService.updateActivity(
                id,
                dto.title(),
                dto.description(),
                dto.locationId(),
                dto.startTime(),
                dto.endTime(),
                dto.verified()
        );

        return ResponseEntity.ok(ActivityDto.fromActivity(updatedActivity));
    }
}
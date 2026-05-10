package kdg.be.com.integration4.webapi;

import kdg.be.com.integration4.domain.enums.UserRole;
import kdg.be.com.integration4.service.ActivityService;
import kdg.be.com.integration4.service.AdminAnalyticsService;
import kdg.be.com.integration4.service.ReportService;
import kdg.be.com.integration4.service.UserService;
import kdg.be.com.integration4.webapi.dto.activity.ModeratorActivityDto;
import kdg.be.com.integration4.webapi.dto.analytics.AdminAnalyticsDto;
import kdg.be.com.integration4.webapi.dto.analytics.Co2OverTimeDto;
import kdg.be.com.integration4.webapi.dto.analytics.Co2PerActivityDto;
import kdg.be.com.integration4.webapi.dto.analytics.Co2PerUserDto;
import kdg.be.com.integration4.webapi.dto.users.AdminActionDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminApiController {

    private final UserService userService;
    private final ReportService reportService;
    private final AdminAnalyticsService adminAnalyticsService;
    private final ActivityService activityService;

    public AdminApiController(UserService userService,
                              ReportService reportService,
                              AdminAnalyticsService adminAnalyticsService,
                              ActivityService activityService) {
        this.userService = userService;
        this.reportService = reportService;
        this.adminAnalyticsService = adminAnalyticsService;
        this.activityService = activityService;
    }

    @PatchMapping("/users/{id}/role")
    public ResponseEntity<AdminActionDto> changeRole(@PathVariable Long id,
                                                     @RequestBody String role) {
        userService.changeUserRole(id, UserRole.valueOf(role));
        return ResponseEntity.ok(new AdminActionDto("updated"));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/reports/{id}/status")
    public ResponseEntity<AdminActionDto> updateStatus(@PathVariable Long id,
                                                       @RequestBody String status) {
        reportService.updateStatus(id, status);
        return ResponseEntity.ok(new AdminActionDto(status));
    }

    @PostMapping("/reports/{id}/ban")
    public ResponseEntity<AdminActionDto> banUser(@PathVariable Long id) {
        reportService.banUserFromReport(id);
        return ResponseEntity.ok(new AdminActionDto("banned"));
    }

    @GetMapping("/analytics")
    public AdminAnalyticsDto getAnalytics(
            @RequestParam(defaultValue = "MONTHLY") String period) {
        return adminAnalyticsService.getAnalytics(period);
    }

    @GetMapping("/analytics/co2-over-time")
    public List<Co2OverTimeDto> getCo2OverTime(
            @RequestParam(defaultValue = "MONTHLY") String period) {
        return adminAnalyticsService.getCo2OverTime(period);
    }

    @GetMapping("/analytics/co2-per-user")
    public List<Co2PerUserDto> getCo2PerUser() {
        return adminAnalyticsService.getCo2PerUser(
                adminAnalyticsService.getAllGroups()
        );
    }

    @GetMapping("/analytics/co2-per-activity")
    public List<Co2PerActivityDto> getCo2PerActivity() {
        var groups = adminAnalyticsService.getAllGroups();
        return adminAnalyticsService.getCo2PerActivity(groups);
    }

    @GetMapping("/activities/pending")
    public List<ModeratorActivityDto> getPendingActivities() {
        return activityService.getPendingVerificationActivities()
                .stream()
                .map(ModeratorActivityDto::fromActivity)
                .toList();
    }

    @PatchMapping("/activities/{id}/verify")
    public ResponseEntity<AdminActionDto> verifyActivity(@PathVariable Long id) {
        activityService.updateVerified(id, true);
        return ResponseEntity.ok(new AdminActionDto("verified"));
    }

    @PatchMapping("/activities/{id}/unverify")
    public ResponseEntity<AdminActionDto> unverifyActivity(@PathVariable Long id) {
        activityService.updateVerified(id, false);
        return ResponseEntity.ok(new AdminActionDto("unverified"));
    }

    @PostMapping("/users/{id}/unban")
    public ResponseEntity<AdminActionDto> unbanUser(@PathVariable Long id) {
        reportService.unbanUser(id);
        return ResponseEntity.ok(new AdminActionDto("unbanned"));
    }
}
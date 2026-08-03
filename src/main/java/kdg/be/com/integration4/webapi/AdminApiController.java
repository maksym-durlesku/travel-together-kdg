package kdg.be.com.integration4.webapi;

import kdg.be.com.integration4.domain.enums.AnalyticsPeriod;
import kdg.be.com.integration4.domain.enums.UserRole;
import kdg.be.com.integration4.service.ActivityService;
import kdg.be.com.integration4.service.AdminAnalyticsService;
import kdg.be.com.integration4.service.ReportService;
import kdg.be.com.integration4.service.UserService;
import kdg.be.com.integration4.webapi.dto.activity.ModeratorActivityDto;
import kdg.be.com.integration4.webapi.dto.activity.ModeratorActivityMapper;
import kdg.be.com.integration4.webapi.dto.analytics.AdminAnalyticsDto;
import kdg.be.com.integration4.webapi.dto.analytics.Co2OverTimeDto;
import kdg.be.com.integration4.webapi.dto.analytics.Co2PerActivityDto;
import kdg.be.com.integration4.webapi.dto.analytics.Co2PerUserDto;
import kdg.be.com.integration4.webapi.dto.users.AdminActionDto;
import kdg.be.com.integration4.webapi.dto.users.AdminRoleUpdateDto;
import kdg.be.com.integration4.webapi.dto.users.ReportStatusUpdateDto;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminApiController {

    private final UserService userService;
    private final ReportService reportService;
    private final AdminAnalyticsService adminAnalyticsService;
    private final ActivityService activityService;
    private final ModeratorActivityMapper moderatorActivityMapper;

    public AdminApiController(UserService userService,
                              ReportService reportService,
                              AdminAnalyticsService adminAnalyticsService,
                              ActivityService activityService,
                              ModeratorActivityMapper moderatorActivityMapper) {
        this.userService = userService;
        this.reportService = reportService;
        this.adminAnalyticsService = adminAnalyticsService;
        this.activityService = activityService;
        this.moderatorActivityMapper = moderatorActivityMapper;
    }

    @PatchMapping("/users/{id}/role")
    public ResponseEntity<AdminActionDto> changeRole(@PathVariable Long id, @RequestBody AdminRoleUpdateDto dto) {
        userService.changeUserRole(id, UserRole.valueOf(dto.role()));
        return ResponseEntity.ok(new AdminActionDto("updated"));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/reports/{id}/status")
    public ResponseEntity<AdminActionDto> updateStatus(@PathVariable Long id, @RequestBody ReportStatusUpdateDto dto) {
        reportService.updateStatus(id, dto.status());
        return ResponseEntity.ok(new AdminActionDto(dto.status()));
    }

    @PostMapping("/reports/{id}/ban")
    public ResponseEntity<AdminActionDto> banUser(@PathVariable Long id) {
        reportService.banUserFromReport(id);
        return ResponseEntity.ok(new AdminActionDto("banned"));
    }

    @PostMapping("/users/{id}/unban")
    public ResponseEntity<AdminActionDto> unbanUser(@PathVariable Long id) {
        reportService.unbanUser(id);
        return ResponseEntity.ok(new AdminActionDto("unbanned"));
    }

    @GetMapping("/analytics")
    public AdminAnalyticsDto getAnalytics(@RequestParam(defaultValue = "MONTHLY") AnalyticsPeriod period) {
        return adminAnalyticsService.getAnalytics(period);
    }

    @GetMapping("/analytics/co2-over-time")
    public List<Co2OverTimeDto> getCo2OverTime(@RequestParam(defaultValue = "MONTHLY") AnalyticsPeriod period) {
        return adminAnalyticsService.getCo2OverTime(period);
    }

    @GetMapping("/analytics/co2-per-user")
    public List<Co2PerUserDto> getCo2PerUser(@RequestParam(required = false) Integer limit) {
        List<Co2PerUserDto> users = adminAnalyticsService.getCo2PerUser(
                adminAnalyticsService.getAllGroups()
        );

        return limitList(users, limit);
    }

    @GetMapping("/analytics/co2-per-activity")
    public List<Co2PerActivityDto> getCo2PerActivity(@RequestParam(required = false) Integer limit) {
        List<Co2PerActivityDto> activities = adminAnalyticsService.getCo2PerActivity(
                adminAnalyticsService.getAllGroups()
        );

        return limitList(activities, limit);
    }

    @GetMapping("/activities/pending")
    public List<ModeratorActivityDto> getPendingActivities(@RequestParam(required = false) Integer limit) {
        List<ModeratorActivityDto> activities = activityService.getPendingVerificationActivities()
                .stream()
                .map(moderatorActivityMapper::toModeratorActivityDto)
                .toList();

        return limitList(activities, limit);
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

    private <T> List<T> limitList(List<T> items, Integer limit) {
        if (limit == null || limit <= 0 || items.size() <= limit) {
            return items;
        }

        return items.subList(0, limit);
    }
}
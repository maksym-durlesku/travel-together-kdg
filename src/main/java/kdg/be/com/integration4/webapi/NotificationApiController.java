package kdg.be.com.integration4.webapi;

import kdg.be.com.integration4.service.NotificationService;
import kdg.be.com.integration4.webapi.dto.notifications.NotificationDto;
import kdg.be.com.integration4.webapi.dto.notifications.NotificationDtoMapper;
import kdg.be.com.integration4.webapi.dto.notifications.NotificationSummaryDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationApiController {
    private final NotificationService notificationService;
    private final NotificationDtoMapper notificationMapper;

    public NotificationApiController(NotificationService notificationService,
                                      NotificationDtoMapper notificationMapper) {
        this.notificationService = notificationService;
        this.notificationMapper = notificationMapper;
    }

    @GetMapping("/navbar")
    public ResponseEntity<Map<String, Object>> getNavbarData() {
        NotificationSummaryDto summary =
                notificationService.getNavbarNotificationsForCurrentUser();

        return ResponseEntity.ok(Map.of(
                "count", summary.count(),
                "notifications", summary.notifications().stream()
                        .map(notificationMapper::toNotificationDto)
                        .toList()
        ));
    }

    @DeleteMapping("/delete-all")
    public ResponseEntity<Void> deleteAll() {
        notificationService.deleteAllNotifications();
        return ResponseEntity.ok().build();
    }
}

package kdg.be.com.integration4.webapi;

import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.security.AuthenticatedUserService;
import kdg.be.com.integration4.service.NotificationService;
import kdg.be.com.integration4.webapi.dto.notifications.NotificationDto;
import kdg.be.com.integration4.webapi.dto.notifications.NotificationMapper;
import kdg.be.com.integration4.webapi.dto.notifications.NotificationSummaryDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationApiController {
    private final NotificationService notificationService;
    private final AuthenticatedUserService authenticatedUserService;
    private final NotificationMapper notificationMapper;

    public NotificationApiController(NotificationService notificationService,
                                      AuthenticatedUserService authenticatedUserService,
                                      NotificationMapper notificationMapper) {
        this.notificationService = notificationService;
        this.authenticatedUserService = authenticatedUserService;
        this.notificationMapper = notificationMapper;
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Map<String, Long>> getUnreadCount() {
        NotificationSummaryDto summary =
                notificationService.getNavbarNotificationsForCurrentUser();
        return ResponseEntity.ok(Map.of("count", summary.count()));
    }

    @GetMapping("/top-unread")
    public ResponseEntity<List<NotificationDto>> getTopUnread() {
        NotificationSummaryDto summary =
                notificationService.getNavbarNotificationsForCurrentUser();
        List<NotificationDto> notifications = summary.notifications().stream()
                .map(notificationMapper::toNotificationDto)
                .toList();
        return ResponseEntity.ok(notifications);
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

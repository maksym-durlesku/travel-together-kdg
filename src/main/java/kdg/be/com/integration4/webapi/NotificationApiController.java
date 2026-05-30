package kdg.be.com.integration4.webapi;

import kdg.be.com.integration4.domain.Notification;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.service.NotificationService;
import kdg.be.com.integration4.service.UserService;
import kdg.be.com.integration4.webapi.dto.notifications.NotificationDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationApiController {
    private final NotificationService notificationService;
    private final UserService userService;

    public NotificationApiController(NotificationService notificationService,
                                      UserService userService) {
        this.notificationService = notificationService;
        this.userService = userService;
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Map<String, Long>> getUnreadCount() {
        User currentUser = userService.getCurrentUser();
        long count = notificationService.getUnreadCount(currentUser.getId());
        return ResponseEntity.ok(Map.of("count", count));
    }

    @GetMapping("/top-unread")
    public ResponseEntity<List<NotificationDto>> getTopUnread() {
        User currentUser = userService.getCurrentUser();
        List<NotificationDto> notifications = notificationService
                .getUserNotifications(currentUser.getId())
                .stream()
                .filter(n -> !n.read())
                .limit(5)
                .toList();
        return ResponseEntity.ok(notifications);
    }

    @DeleteMapping("/delete-all")
    public ResponseEntity<Void> deleteAll() {
        User currentUser = userService.getCurrentUser();
        notificationService.deleteAllNotifications();
        return ResponseEntity.ok().build();
    }
}

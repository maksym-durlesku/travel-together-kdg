package kdg.be.com.integration4.webapi;

import kdg.be.com.integration4.domain.Notification;
import kdg.be.com.integration4.service.NotificationService;
import kdg.be.com.integration4.service.UserService;
import kdg.be.com.integration4.webapi.dto.notifications.NotificationDto;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationApiController {
    private final NotificationService notificationService;
    private final UserService userService;

    public NotificationApiController(NotificationService notificationService, UserService userService) {
        this.notificationService = notificationService;
        this.userService = userService;
    }

    @GetMapping
    public List<NotificationDto> getNotifications() {
        Long userId = userService.getCurrentUser().getId();
        return notificationService.getUserNotifications(userId);
    }

    @GetMapping("/unread")
    public List<Notification> getUnread() {
        Long userId = userService.getCurrentUser().getId();
        return notificationService.getLastUnreadNotifications(userId);
    }

    @GetMapping("/unread-count")
    public long unreadCount() {
        Long userId = userService.getCurrentUser().getId();
        return notificationService.getUnreadCount(userId);
    }

    @PostMapping("/{id}/read")
    public void markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
    }
}

package kdg.be.com.integration4.controller;

import kdg.be.com.integration4.domain.Notification;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.service.NotificationService;
import kdg.be.com.integration4.service.UserService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

@ControllerAdvice
public class NavbarControllerAdvice {

    private final NotificationService notificationService;
    private final UserService userService;

    public NavbarControllerAdvice(NotificationService notificationService,
                                  UserService userService) {
        this.notificationService = notificationService;
        this.userService = userService;
    }

    @ModelAttribute("notificationsTop")
    @Transactional(readOnly = true)
    public List<Notification> notificationsTop() {
        try {
            User user = userService.getCurrentUser();
            return notificationService.getLastUnreadNotifications(user.getId());
        } catch (Exception e) {
            return List.of();
        }
    }

    @ModelAttribute("unreadCount")
    @Transactional(readOnly = true)
    public long unreadCount() {
        try {
            User user = userService.getCurrentUser();
            return notificationService.getUnreadCount(user.getId());
        } catch (Exception e) {
            return 0;
        }
    }
}
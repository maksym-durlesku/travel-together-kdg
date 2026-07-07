package kdg.be.com.integration4.controller;

import kdg.be.com.integration4.controller.exceptions.NotAuthenticatedException;
import kdg.be.com.integration4.domain.Notification;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.service.NotificationService;
import kdg.be.com.integration4.service.UserService;
import org.springframework.ui.Model;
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

    @ModelAttribute
    public void addNavbarAttributes(Model model) {
        try {
            User user = userService.getCurrentUser();

            List<Notification> unread =
                    notificationService.getLastUnreadNotifications(user.getId());

            model.addAttribute("notificationsTop", unread);
            model.addAttribute("unreadCount",
                    notificationService.getUnreadCount(user.getId()));

        } catch (NotAuthenticatedException e) {
            model.addAttribute("notificationsTop", List.of());
            model.addAttribute("unreadCount", 0L);
        }
    }
}
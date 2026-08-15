package kdg.be.com.integration4.controller;

import kdg.be.com.integration4.domain.Notification;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.security.AuthenticatedUserService;
import kdg.be.com.integration4.service.NotificationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class NotificationController {

    private final NotificationService notificationService;
    private final AuthenticatedUserService authenticatedUserService;

    public NotificationController(NotificationService notificationService,
                                  AuthenticatedUserService authenticatedUserService) {
        this.notificationService = notificationService;
        this.authenticatedUserService = authenticatedUserService;
    }

    @GetMapping("/notifications")
    public String getNotifications(Model model) {
        User currentUser = authenticatedUserService.getCurrentUser();

        model.addAttribute("notifications",
                notificationService.getUserNotifications(currentUser.getId()));

        return "notification/notifications";
    }

    @PostMapping("/notifications/read/{id}")
    public String markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return "redirect:/notifications";
    }

    @GetMapping("/notifications/go/{id}")
    public String goToNotification(@PathVariable Long id) {
        Notification notification = notificationService.getUserNotification(id);

        notificationService.markAsRead(id);

        return "redirect:" + notification.getLink();
    }

    @PostMapping("/notifications/read-all")
    public String markAllAsRead() {
        notificationService.markAllAsRead();
        return "redirect:/notifications";
    }

    @PostMapping("/notifications/{id}/delete")
    public String deleteNotification(@PathVariable Long id) {
        notificationService.deleteNotification(id);
        return "redirect:/notifications";
    }

}
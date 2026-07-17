package kdg.be.com.integration4.controller;

import kdg.be.com.integration4.controller.exceptions.NotAuthenticatedException;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.security.AuthenticatedUserService;
import kdg.be.com.integration4.service.NotificationService;
import kdg.be.com.integration4.webapi.dto.notifications.NotificationSummaryDto;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

@ControllerAdvice
public class NavbarControllerAdvice {

    private final NotificationService notificationService;
    private final AuthenticatedUserService authenticatedUserService;

    public NavbarControllerAdvice(NotificationService notificationService,
                                  AuthenticatedUserService authenticatedUserService) {
        this.notificationService = notificationService;
        this.authenticatedUserService = authenticatedUserService;
    }

    @ModelAttribute
    public void addNavbarAttributes(Model model) {
        try {
            User user = authenticatedUserService.getCurrentUser();

            NotificationSummaryDto notificationSummary =
                    notificationService.getNavbarNotifications(user.getId());

            model.addAttribute("notificationsTop", notificationSummary.notifications());
            model.addAttribute("unreadCount", notificationSummary.count());

        } catch (NotAuthenticatedException e) {
            model.addAttribute("notificationsTop", List.of());
            model.addAttribute("unreadCount", 0L);
        }
    }
}
package kdg.be.com.integration4.controller;

import kdg.be.com.integration4.controller.viewmodel.DashboardViewModel;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.security.AuthenticatedUserService;
import kdg.be.com.integration4.service.DashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final DashboardService dashboardService;
    private final AuthenticatedUserService authenticatedUserService;

    public DashboardController(DashboardService dashboardService,
                               AuthenticatedUserService authenticatedUserService) {
        this.dashboardService = dashboardService;
        this.authenticatedUserService = authenticatedUserService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        User currentUser = authenticatedUserService.getCurrentUser();
        DashboardViewModel dashboard = dashboardService.getDashboardForUser(currentUser);

        model.addAttribute("dashboard", dashboard);

        return "dashboard/dashboard";
    }
}
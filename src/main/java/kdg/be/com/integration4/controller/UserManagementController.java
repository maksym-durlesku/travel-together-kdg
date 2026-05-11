package kdg.be.com.integration4.controller;

import kdg.be.com.integration4.domain.Report;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.domain.enums.UserRole;
import kdg.be.com.integration4.security.AuthenticatedUserService;
import kdg.be.com.integration4.service.ReportService;
import kdg.be.com.integration4.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class UserManagementController {

    private static final int ADMIN_PANEL_PREVIEW_LIMIT = 10;

    private final UserService userService;
    private final AuthenticatedUserService authenticatedUserService;
    private final ReportService reportService;

    public UserManagementController(UserService userService,
                                    AuthenticatedUserService authenticatedUserService,
                                    ReportService reportService) {
        this.userService = userService;
        this.authenticatedUserService = authenticatedUserService;
        this.reportService = reportService;
    }

    @GetMapping("/users")
    @PreAuthorize("@userService.canManageRoles(@authenticatedUserService.getCurrentCustomUser().userId)")
    public String getAdminPanel(Model model) {
        List<User> allUsers = userService.getAllUsers();
        List<Report> allReports = reportService.getAllReports();

        model.addAttribute("users", limitList(allUsers, ADMIN_PANEL_PREVIEW_LIMIT));
        model.addAttribute("reports", limitList(allReports, ADMIN_PANEL_PREVIEW_LIMIT));
        model.addAttribute("totalUsers", allUsers.size());
        model.addAttribute("totalReports", allReports.size());
        model.addAttribute("previewLimit", ADMIN_PANEL_PREVIEW_LIMIT);

        addCommonAdminAttributes(model);

        return "users/admin-panel";
    }

    @GetMapping("/users/list")
    @PreAuthorize("@userService.canManageRoles(@authenticatedUserService.getCurrentCustomUser().userId)")
    public String getAllUsersPage(Model model) {
        model.addAttribute("users", userService.getAllUsers());

        addCommonAdminAttributes(model);

        return "users/admin-users-list";
    }

    @GetMapping("/reports")
    @PreAuthorize("@userService.canManageRoles(@authenticatedUserService.getCurrentCustomUser().userId)")
    public String getReportsPage(Model model) {
        model.addAttribute("reports", reportService.getAllReports());

        addCommonAdminAttributes(model);

        return "users/admin-reports-list";
    }

    @GetMapping("/activities/pending")
    @PreAuthorize("@userService.canManageRoles(@authenticatedUserService.getCurrentCustomUser().userId)")
    public String getPendingActivitiesPage() {
        return "users/admin-pending-activities";
    }

    @GetMapping("/analytics")
    @PreAuthorize("@userService.canManageRoles(@authenticatedUserService.getCurrentCustomUser().userId)")
    public String getAnalyticsPage() {
        return "users/admin-analytics-details";
    }

    @PostMapping("/users/{id}/role")
    @PreAuthorize("@userService.canManageRoles(@authenticatedUserService.getCurrentCustomUser().userId)")
    public String changeUserRole(@PathVariable Long id,
                                 @RequestParam UserRole role) {
        userService.changeUserRole(id, role);
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/delete")
    @PreAuthorize("@userService.canManageRoles(@authenticatedUserService.getCurrentCustomUser().userId)")
    public String deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return "redirect:/admin/users";
    }

    @GetMapping("/users/{id}")
    @PreAuthorize("@userService.canManageRoles(@authenticatedUserService.getCurrentCustomUser().userId)")
    public String getUserDetails(@PathVariable Long id, Model model) {
        model.addAttribute("user", userService.getUserById(id));
        model.addAttribute("activities", userService.getUserActivities(id));
        model.addAttribute("groups", userService.getUserTravelGroups(id));

        return "users/admin-user-details";
    }

    @PostMapping("/users/reports/{id}/status")
    @PreAuthorize("@userService.canManageRoles(@authenticatedUserService.getCurrentCustomUser().userId)")
    public String updateReportStatus(@PathVariable Long id,
                                     @RequestParam String status) {
        reportService.updateStatus(id, status);

        return "redirect:/admin/users";
    }

    @PostMapping("/users/reports/{id}/ban")
    @PreAuthorize("@userService.canManageRoles(@authenticatedUserService.getCurrentCustomUser().userId)")
    public String banUserFromReport(@PathVariable Long id) {
        reportService.banUserFromReport(id);

        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/unban")
    @PreAuthorize("@userService.canManageRoles(@authenticatedUserService.getCurrentCustomUser().userId)")
    public String unbanUser(@PathVariable Long id) {
        reportService.unbanUser(id);

        return "redirect:/admin/users";
    }

    private void addCommonAdminAttributes(Model model) {
        model.addAttribute("roles", UserRole.values());
        model.addAttribute("currentUserId", authenticatedUserService.getCurrentCustomUser().getUserId());
    }

    private <T> List<T> limitList(List<T> items, int limit) {
        if (items == null || items.size() <= limit) {
            return items;
        }

        return items.subList(0, limit);
    }
}
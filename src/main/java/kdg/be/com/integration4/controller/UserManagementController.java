package kdg.be.com.integration4.controller;

import kdg.be.com.integration4.domain.enums.UserRole;
import kdg.be.com.integration4.security.AuthenticatedUserService;
import kdg.be.com.integration4.service.ReportService;
import kdg.be.com.integration4.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/users")
public class UserManagementController {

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

    @GetMapping
    @PreAuthorize("@userService.canManageRoles(@authenticatedUserService.getCurrentCustomUser().userId)")
    public String getAllUsers(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("roles", UserRole.values());
        model.addAttribute("currentUserId", authenticatedUserService.getCurrentCustomUser().getUserId());
        model.addAttribute("reports", reportService.getAllReports());
        return "users/admin-panel";
    }

    @PostMapping("/{id}/role")
    @PreAuthorize("@userService.canManageRoles(@authenticatedUserService.getCurrentCustomUser().userId)")
    public String changeUserRole(@PathVariable Long id,
                                 @RequestParam UserRole role) {
        userService.changeUserRole(id, role);
        return "redirect:/admin/users";
    }

    @PostMapping("/{id}/delete")
    @PreAuthorize("@userService.canManageRoles(@authenticatedUserService.getCurrentCustomUser().userId)")
    public String deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return "redirect:/admin/users";
    }

    @GetMapping("/{id}")
    @PreAuthorize("@userService.canManageRoles(@authenticatedUserService.getCurrentCustomUser().userId)")
    public String getUserDetails(@PathVariable Long id, Model model) {

        model.addAttribute("user", userService.getUserById(id));
        model.addAttribute("activities", userService.getUserActivities(id));
        model.addAttribute("groups", userService.getUserTravelGroups(id));

        return "users/admin-user-details";
    }

    @PostMapping("/reports/{id}/status")
    @PreAuthorize("@userService.canManageRoles(@authenticatedUserService.getCurrentCustomUser().userId)")
    public String updateReportStatus(@PathVariable Long id,
                                     @RequestParam String status) {

        reportService.updateStatus(id, status);

        return "redirect:/admin/users";
    }

    @PostMapping("/reports/{id}/ban")
    @PreAuthorize("@userService.canManageRoles(@authenticatedUserService.getCurrentCustomUser().userId)")
    public String banUserFromReport(@PathVariable Long id) {

        reportService.banUserFromReport(id);

        return "redirect:/admin/users";
    }

    @PostMapping("/{id}/unban")
    @PreAuthorize("@userService.canManageRoles(@authenticatedUserService.getCurrentCustomUser().userId)")
    public String unbanUser(@PathVariable Long id) {
        reportService.unbanUser(id);
        return "redirect:/admin/users";
    }
}
package kdg.be.com.integration4.webapi;

import kdg.be.com.integration4.domain.enums.UserRole;
import kdg.be.com.integration4.service.ReportService;
import kdg.be.com.integration4.service.UserService;
import kdg.be.com.integration4.webapi.dto.users.AdminActionDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminApiController {

    private final UserService userService;
    private final ReportService reportService;

    public AdminApiController(UserService userService, ReportService reportService) {
        this.userService = userService;
        this.reportService = reportService;
    }

    @PatchMapping("/users/{id}/role")
    public ResponseEntity<AdminActionDto> changeRole(@PathVariable Long id,
                                                     @RequestBody String role) {
        userService.changeUserRole(id, UserRole.valueOf(role));
        return ResponseEntity.ok(new AdminActionDto("updated"));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/reports/{id}/status")
    public ResponseEntity<AdminActionDto> updateStatus(@PathVariable Long id,
                                                       @RequestBody String status) {
        reportService.updateStatus(id, status);
        return ResponseEntity.ok(new AdminActionDto(status));
    }

    @PostMapping("/reports/{id}/ban")
    public ResponseEntity<AdminActionDto> banUser(@PathVariable Long id) {
        reportService.banUserFromReport(id);
        return ResponseEntity.ok(new AdminActionDto("banned"));
    }
}
package kdg.be.com.integration4.controller;

import kdg.be.com.integration4.service.ReportService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping("/{userId}")
    public String createReport(@PathVariable Long userId,
                               @RequestParam String reason) {

        reportService.createReport(userId, reason);

        return "redirect:/profile/" + userId;
    }
}
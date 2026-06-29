package kdg.be.com.integration4.service;

import kdg.be.com.integration4.controller.exceptions.ResourceNotFoundException;
import kdg.be.com.integration4.controller.exceptions.ValidationException;
import kdg.be.com.integration4.domain.Report;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.domain.enums.ReportStatus;
import kdg.be.com.integration4.repository.ReportRepository;
import kdg.be.com.integration4.repository.UserRepository;
import kdg.be.com.integration4.security.AuthenticatedUserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReportService {

    private final ReportRepository reportRepository;
    private final UserRepository userRepository;
    private final AuthenticatedUserService authenticatedUserService;

    public ReportService(ReportRepository reportRepository,
                         UserRepository userRepository,
                         AuthenticatedUserService authenticatedUserService) {
        this.reportRepository = reportRepository;
        this.userRepository = userRepository;
        this.authenticatedUserService = authenticatedUserService;
    }

    @Transactional
    public void createReport(Long reportedUserId, String reason) {

        User reporter = authenticatedUserService.getCurrentUser();

        if (reportedUserId.equals(reporter.getId())) {
            throw new ValidationException("You cannot report yourself.");
        }

        if (reason == null || reason.isBlank()) {
            throw new ValidationException("Reason cannot be empty.");
        }

        User reportedUser = userRepository.findById(reportedUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        Report report = new Report();
        report.setReportedBy(reporter);
        report.setReportedUser(reportedUser);
        report.setReason(reason);
        report.setReportStatus(ReportStatus.OPEN);
        report.setCreatedAt(LocalDateTime.now());

        reportRepository.save(report);
    }

    @Transactional(readOnly = true)
    public List<Report> getAllReports() {
        return reportRepository.findAllWithUsers();
    }

    @Transactional(readOnly = true)
    public List<Report> getOpenReports() {
        return reportRepository.findByReportStatus(ReportStatus.OPEN);
    }

    @PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN', 'SUPER_ADMIN')")
    public void updateStatus(Long id, String status) {
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found."));

        try {
            report.setReportStatus(ReportStatus.valueOf(status));
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Invalid status.");
        }

        reportRepository.save(report);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN', 'SUPER_ADMIN')")
    public void banUserFromReport(Long reportId) {

        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found."));

        User userToBan = report.getReportedUser();

        userToBan.setBanned(true);

        report.setReportStatus(ReportStatus.CLOSED);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public void unbanUser(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        user.setBanned(false);
    }
}
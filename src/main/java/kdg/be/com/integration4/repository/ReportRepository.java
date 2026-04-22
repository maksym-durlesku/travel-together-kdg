package kdg.be.com.integration4.repository;

import kdg.be.com.integration4.domain.Report;
import kdg.be.com.integration4.domain.enums.ReportStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ReportRepository extends JpaRepository<Report, Long> {

    List<Report> findByReportStatus(ReportStatus status);

    List<Report> findByReportedUserId(Long userId);

    List<Report> findByReportedById(Long userId);

    @Query("""
        SELECT r FROM Report r
        JOIN FETCH r.reportedBy
        JOIN FETCH r.reportedUser
        ORDER BY r.createdAt DESC
    """)
    List<Report> findAllWithUsers();
}
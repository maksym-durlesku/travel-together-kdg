package kdg.be.com.integration4.repository;

import kdg.be.com.integration4.domain.Report;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ReportRepository extends JpaRepository<Report, Long> {
    @Query("""
        SELECT r FROM Report r
        JOIN FETCH r.reportedBy
        JOIN FETCH r.reportedUser
        ORDER BY r.createdAt DESC
    """)
    List<Report> findAllWithUsers();

    @Modifying
    @Query("delete from Report report where report.reportedBy.id = :userId")
    void deleteAllByReportedBy_Id(Long userId);

    @Modifying
    @Query("delete from Report report where report.reportedUser.id = :userId")
    void deleteAllByReportedUser_Id(Long userId);
}

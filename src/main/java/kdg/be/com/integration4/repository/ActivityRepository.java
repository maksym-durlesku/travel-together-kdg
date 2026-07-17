package kdg.be.com.integration4.repository;

import kdg.be.com.integration4.domain.Activity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ActivityRepository extends JpaRepository<Activity, Long> {

    @Query("""
        select a
        from Activity a
        left join fetch a.creator
        where a.id = :id
    """)
    Optional<Activity> findByIdWithCreator(@Param("id") Long id);

    void deleteAllByCreator_Id(Long creatorId);

    @Query("""
        select distinct a
        from Activity a
        left join fetch a.creator
        where a.creator.id = :userId
    """)
    List<Activity> findAllByCreatorId(Long userId);

    @Query("""
        select a
        from Activity a
        left join fetch a.creator
        where a.creator.id = :userId
          and a.startTime > :now
        order by a.startTime asc
    """)
    List<Activity> findUpcomingCreatedByUserId(Long userId, LocalDateTime now);

    @Query("""
        select a
        from Activity a
        left join fetch a.creator
        where a.creator.id in :userIds
          and a.startTime > :now
        order by a.startTime asc
    """)
    List<Activity> findUpcomingCreatedByUserIds(List<Long> userIds, LocalDateTime now);

    @Query("""
        select a
        from Activity a
        left join fetch a.creator
        where a.verified = false
        order by a.createdAt asc
    """)
    List<Activity> findUnverifiedActivitiesWithCreator();
}
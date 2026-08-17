package kdg.be.com.integration4.repository;

import kdg.be.com.integration4.domain.Activity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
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

    @Query("""
        select distinct a
        from Activity a
        left join fetch a.creator
        where a.creator.id = :userId
    """)
    List<Activity> findAllByCreatorId(Long userId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Activity activity set activity.creator = null where activity.creator.id = :userId")
    void clearCreatorByUserId(Long userId);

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

    @Query("""
SELECT a FROM Activity a
WHERE (:search = '' OR
       LOWER(a.title) LIKE LOWER(CONCAT('%', :search, '%'))
       OR LOWER(a.description) LIKE LOWER(CONCAT('%', :search, '%'))
       OR LOWER(a.locationLabel) LIKE LOWER(CONCAT('%', :search, '%')))
AND (:verified IS NULL OR a.verified = :verified)
AND (:creatorId IS NULL OR a.creator.id = :creatorId)
AND (:upcoming = false OR a.startTime > :now)
AND (:past = false OR a.startTime <= :now)
ORDER BY a.startTime
""")
    List<Activity> findFilteredActivities(
            @Param("search") String search,
            @Param("verified") Boolean verified,
            @Param("creatorId") Long creatorId,
            @Param("upcoming") boolean upcoming,
            @Param("past") boolean past,
            @Param("now") LocalDateTime now
    );
}

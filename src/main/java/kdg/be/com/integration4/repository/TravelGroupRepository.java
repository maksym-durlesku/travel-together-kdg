package kdg.be.com.integration4.repository;

import kdg.be.com.integration4.domain.TravelGroup;
import kdg.be.com.integration4.domain.enums.TransportType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TravelGroupRepository extends JpaRepository<TravelGroup, Long> {

    @Query("""
            select distinct tg
            from TravelGroup tg
            left join fetch tg.activity
            left join fetch tg.route
            left join fetch tg.creator
            """)
    List<TravelGroup> findAllWithActivity();

    @Query("""
            select tg
            from TravelGroup tg
            left join fetch tg.activity
            left join fetch tg.route
            left join fetch tg.creator
            where tg.id = :id
            """)
    Optional<TravelGroup> findByIdWithDetails(Long id);

    @Query("""
    select distinct tg
    from TravelGroup tg
    left join fetch tg.activity
    left join fetch tg.route
    left join fetch tg.creator
    left join fetch tg.participants p
    left join fetch p.user
""")
    List<TravelGroup> findAllForAnalytics();

    List<TravelGroup> findByActivityId(Long activityId);

    @Query("""
        select tg.route.id
        from TravelGroup tg
        where tg.activity.id = :activityId
          and tg.route is not null
    """)
    List<Long> findRouteIdsByActivityId(Long activityId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from TravelGroup tg where tg.activity.id = :activityId")
    int deleteAllByActivityId(Long activityId);

    @Query("""
        select tg
        from TravelGroup tg
        join fetch tg.activity
        where tg.transportType = :transportType
    """)
    List<TravelGroup> findByTransportType(TransportType transportType);

    List<TravelGroup> findAllByCreator_Id(Long userId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update TravelGroup tg set tg.creator = null where tg.creator.id = :userId")
    int clearCreatorByUserId(Long userId);

    @Query("""
            select distinct tg
            from TravelGroup tg
            left join fetch tg.activity
            left join fetch tg.route
            left join fetch tg.creator
            where tg.creator.id = :userId
            """)
    List<TravelGroup> findAllByCreatorIdWithDetails(Long userId);

    @Query("""
    select distinct tg
    from TravelGroup tg
    left join fetch tg.activity
    left join fetch tg.route
    left join fetch tg.creator
    left join fetch tg.participants p
    left join fetch p.user
    where tg.creator.id = :userId
""")
    List<TravelGroup> findAllByCreatorIdWithParticipants(Long userId);

    @Query("""
SELECT DISTINCT g
FROM TravelGroup g
JOIN FETCH g.activity a
LEFT JOIN FETCH g.creator
WHERE (:search = '' OR
       LOWER(a.title) LIKE LOWER(CONCAT('%', :search, '%'))
       OR LOWER(a.description) LIKE LOWER(CONCAT('%', :search, '%'))
       OR LOWER(a.locationLabel) LIKE LOWER(CONCAT('%', :search, '%')))
AND (:transportType IS NULL OR g.transportType = :transportType)
AND (:creatorId IS NULL OR g.creator.id = :creatorId)
AND (:joined = false OR EXISTS (
       SELECT m
       FROM TravelGroupMember m
       WHERE m.travelGroup.id = g.id
       AND m.user.id = :currentUserId
))
ORDER BY a.startTime
""")
    List<TravelGroup> findFilteredGroups(
            @Param("search") String search,
            @Param("transportType") TransportType transportType,
            @Param("creatorId") Long creatorId,
            @Param("joined") boolean joined,
            @Param("currentUserId") Long currentUserId
    );
}

package kdg.be.com.integration4.repository;

import kdg.be.com.integration4.domain.TravelGroup;
import kdg.be.com.integration4.domain.enums.TransportType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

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

    boolean existsByRoute_Id(Long routeId);

    List<TravelGroup> findByTransportType(TransportType transportType);

    void deleteAllByCreator_Id(Long creatorId);

    List<TravelGroup> findAllByCreator_Id(Long userId);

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

}
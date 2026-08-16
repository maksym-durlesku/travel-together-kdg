package kdg.be.com.integration4.repository;

import kdg.be.com.integration4.domain.TravelGroupMember;
import kdg.be.com.integration4.domain.TravelGroupMember.TravelGroupMemberId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TravelGroupMemberRepository extends JpaRepository<TravelGroupMember, TravelGroupMemberId> {

    @Query("""
        SELECT COUNT(m) > 0
        FROM TravelGroupMember m
        WHERE m.user.id = :userId
          AND m.travelGroup.id = :groupId
    """)
    boolean isUserInGroup(Long userId, Long groupId);

    Optional<TravelGroupMember> findByUser_IdAndTravelGroup_Id(Long userId, Long travelGroupId);

    @Query("""
            select m
            from TravelGroupMember m
            join fetch m.user
            where m.travelGroup.id = :travelGroupId
            """)
    List<TravelGroupMember> findAllByTravelGroupIdWithUser(Long travelGroupId);


    @Query("""
            select distinct m
            from TravelGroupMember m
            join fetch m.user u
            join fetch m.travelGroup tg
            left join fetch tg.activity a
            left join fetch tg.route
            left join fetch m.route
            where u.id <> :userId
              and tg.id in (
                    select myMembership.travelGroup.id
                    from TravelGroupMember myMembership
                    where myMembership.user.id = :userId
              )
            order by tg.id asc
            """)
    List<TravelGroupMember> findMembersFromGroupsJoinedByUser(Long userId);

    @Query("""
            select distinct m
            from TravelGroupMember m
            join fetch m.user u
            join fetch m.travelGroup tg
            join fetch tg.activity a
            left join fetch tg.route
            left join fetch m.route
            where m.user.id = :userId
              and a.startTime > :now
            order by a.startTime asc
            """)
    List<TravelGroupMember> findUpcomingByUserId(Long userId, LocalDateTime now);

    @Query("""
            select distinct m
            from TravelGroupMember m
            join fetch m.user u
            join fetch m.travelGroup tg
            join fetch tg.activity a
            left join fetch tg.route
            left join fetch m.route
            where u.id in :userIds
              and a.startTime > :now
            order by a.startTime asc
            """)
    List<TravelGroupMember> findUpcomingByUserIds(List<Long> userIds, LocalDateTime now);

    @Modifying
    @Query("delete from TravelGroupMember member where member.travelGroup.id = :travelGroupId")
    int deleteAllByTravelGroup_Id(Long travelGroupId);

    void deleteByUser_IdAndTravelGroup_Id(Long userId, Long travelGroupId);

    @Modifying
    @Query("delete from TravelGroupMember member where member.user.id = :userId")
    int deleteAllByUser_Id(Long userId);

    @Modifying
    @Query("""
        delete from TravelGroupMember member
        where member.travelGroup.activity.id = :activityId
    """)
    int deleteAllByActivityId(Long activityId);

    int countByTravelGroupId(Long travelGroupId);

    @Query("""
    select m
    from TravelGroupMember m
    join fetch m.travelGroup tg
    left join fetch tg.route
    left join fetch tg.activity
    where m.user.id = :userId
""")
    List<TravelGroupMember> findAllByUserIdWithTravelGroup(Long userId);

    @Query("""
    SELECT tgm.travelGroup.id FROM TravelGroupMember tgm
    WHERE tgm.user.id = :userId AND tgm.travelGroup.id IN :groupIds
    """)
    List<Long> findGroupIdsUserIsMemberOf(Long userId, List<Long> groupIds);

    @Query("""
    select distinct m
    from TravelGroupMember m
    join fetch m.travelGroup tg
    left join fetch tg.route
    left join fetch tg.activity
    left join fetch tg.participants p
    left join fetch p.user
    where m.user.id = :userId
""")
    List<TravelGroupMember> findAllByUserIdForAnalytics(Long userId);
}

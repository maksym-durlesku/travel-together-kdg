package kdg.be.com.integration4.repository;

import kdg.be.com.integration4.domain.TravelGroupMember;
import kdg.be.com.integration4.domain.TravelGroupMember.TravelGroupMemberId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface TravelGroupMemberRepository extends JpaRepository<TravelGroupMember, TravelGroupMemberId> {

    boolean existsByUser_IdAndTravelGroup_Id(Long userId, Long travelGroupId);

    Optional<TravelGroupMember> findByUser_IdAndTravelGroup_Id(Long userId, Long travelGroupId);

    @Query("""
            select m
            from TravelGroupMember m
            join fetch m.user
            where m.travelGroup.id = :travelGroupId
            """)
    List<TravelGroupMember> findAllByTravelGroupIdWithUser(Long travelGroupId);

    void deleteByTravelGroup_Id(Long travelGroupId);

    void deleteByUser_IdAndTravelGroup_Id(Long userId, Long travelGroupId);
}
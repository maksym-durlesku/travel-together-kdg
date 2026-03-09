package kdg.be.com.integration4.repository;

import kdg.be.com.integration4.domain.TravelGroupMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TravelGroupMemberRepository extends JpaRepository<TravelGroupMember, Long> {
    boolean existsByUserIdAndTravelGroupId(Long userId, Long travelGroupId);

    Optional<TravelGroupMember> findByUserIdAndTravelGroupId(Long userId, Long travelGroupId);

    List<TravelGroupMember> findByTravelGroupId(Long travelGroupId);

    void deleteByTravelGroupId(Long travelGroupId);
}
package kdg.be.com.integration4.repository;

import kdg.be.com.integration4.domain.TravelGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TravelGroupRepository extends JpaRepository<TravelGroup, Long> {
    List<TravelGroup> findByActivityId(Long activityId);
}
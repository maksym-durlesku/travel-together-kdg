package kdg.be.com.integration4.repository;

import kdg.be.com.integration4.domain.Activity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActivityRepository extends JpaRepository<Activity, Long> {
}

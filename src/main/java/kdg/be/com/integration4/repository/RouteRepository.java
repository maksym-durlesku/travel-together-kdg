package kdg.be.com.integration4.repository;

import kdg.be.com.integration4.domain.Route;
import kdg.be.com.integration4.domain.TravelGroup;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RouteRepository extends JpaRepository<Route, Long> {
}

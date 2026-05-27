package kdg.be.com.integration4.repository;

import kdg.be.com.integration4.domain.Route;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RouteRepository extends JpaRepository<Route, Long> {

    @EntityGraph(attributePaths = "transitSteps")
    Optional<Route> findById(Long id);

}
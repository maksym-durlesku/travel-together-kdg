package kdg.be.com.integration4.repository;

import kdg.be.com.integration4.domain.Route;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface RouteRepository extends JpaRepository<Route, Long> {

    @EntityGraph(attributePaths = "transitSteps")
    Optional<Route> findById(Long id);

    @Modifying
    @Query(value = "delete from route_times where route_id in (:routeIds)", nativeQuery = true)
    void deleteTimesByRouteIds(List<Long> routeIds);

    @Modifying
    @Query(value = "delete from route_transport_types where route_id in (:routeIds)", nativeQuery = true)
    void deleteTransportTypesByRouteIds(List<Long> routeIds);

    @Modifying
    @Query(value = "delete from route_locations where route_id in (:routeIds)", nativeQuery = true)
    void deleteLocationsByRouteIds(List<Long> routeIds);

    @Modifying
    @Query(value = "delete from route_transit_steps where route_id in (:routeIds)", nativeQuery = true)
    void deleteTransitStepsByRouteIds(List<Long> routeIds);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from Route route where route.id in :routeIds")
    void deleteAllByIds(List<Long> routeIds);

}

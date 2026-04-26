package kdg.be.com.integration4.service;

import kdg.be.com.integration4.domain.Route;
import kdg.be.com.integration4.domain.enums.TransportType;
import kdg.be.com.integration4.repository.RouteRepository;
import kdg.be.com.integration4.util.Co2Calculator;
import kdg.be.com.integration4.webapi.dto.analytics.Co2ResultDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RouteService {

    private final RouteRepository routeRepository;
    private final DistanceService distanceService;

    public RouteService(RouteRepository routeRepository,
                        DistanceService distanceService) {
        this.routeRepository = routeRepository;
        this.distanceService = distanceService;
    }

    @Transactional
    public Route createRoute(Route route,
                             double fromLat,
                             double fromLon,
                             double toLat,
                             double toLon,
                             int participants,
                             TransportType transportType) {

        if (participants <= 0) {
            throw new IllegalArgumentException("Participants must be > 0");
        }

        if (transportType == null) {
            throw new IllegalArgumentException("Transport type required");
        }

        double distance = distanceService.calculateDistanceKm(
                fromLat, fromLon, toLat, toLon
        );

        double baseline = Co2Calculator.calculateBaseline(distance, participants);
        double actual = Co2Calculator.calculateActual(distance, transportType, participants);
        double savings = Co2Calculator.calculateSavings(baseline, actual);

        route.setDistanceKm(distance);
        route.setBaselineEmissionKg(baseline);
        route.setActualEmissionKg(actual);
        route.setSavedEmissionKg(savings);

        route.setFromLat(fromLat);
        route.setFromLon(fromLon);
        route.setToLat(toLat);
        route.setToLon(toLon);

        route.setTransportTypeList(List.of(transportType));

        return routeRepository.save(route);
    }

    @Transactional(readOnly = true)
    public Route getRouteById(Long id) {
        return routeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Route not found"));
    }

    @Transactional(readOnly = true)
    public Co2ResultDto getCo2ForRoute(Long routeId) {

        Route route = getRouteById(routeId);

        return new Co2ResultDto(
                route.getDistanceKm(),
                route.getBaselineEmissionKg(),
                route.getActualEmissionKg(),
                route.getSavedEmissionKg()
        );
    }
}
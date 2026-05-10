package kdg.be.com.integration4.service;

import kdg.be.com.integration4.domain.Route;
import kdg.be.com.integration4.domain.enums.TransportType;
import kdg.be.com.integration4.repository.RouteRepository;
import kdg.be.com.integration4.webapi.dto.analytics.Co2ResultDto;
import kdg.be.com.integration4.webapi.dto.googlemaps.RouteResponseDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RouteService {

    private final RouteRepository routeRepository;
    private final DistanceService distanceService;
    private final Co2Service co2Service;
    private final GoogleMapsService googleMapsService;

    public RouteService(RouteRepository routeRepository,
                        DistanceService distanceService,
                        Co2Service co2Service,
                        GoogleMapsService googleMapsService) {

        this.routeRepository = routeRepository;
        this.distanceService = distanceService;
        this.co2Service = co2Service;
        this.googleMapsService = googleMapsService;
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

        try {

            String mode = switch (transportType) {
                case WALK -> "walking";
                case CYCLE -> "bicycling";
                case PUBLIC_TRANSPORT -> "transit";
                case CARPOOL -> "driving";
            };

            RouteResponseDto googleRoute = googleMapsService.getRoute(
                    fromLat + "," + fromLon,
                    toLat + "," + toLon,
                    mode
            );

            double distance = Double.parseDouble(
                    googleRoute.getDistance()
                            .replace(" km", "")
                            .replace(",", ".")
            );

            double baseline = co2Service.calculateBaseline(distance, participants);

            double actual = co2Service.calculateActual(
                    distance,
                    transportType,
                    participants
            );

            double savings = co2Service.calculateSavings(baseline, actual);

            route.setDistanceKm(distance);

            route.setBaselineEmissionKg(baseline);
            route.setActualEmissionKg(actual);
            route.setSavedEmissionKg(savings);

            route.setFromLat(fromLat);
            route.setFromLon(fromLon);

            route.setToLat(toLat);
            route.setToLon(toLon);

            route.setEncodedPolyline(
                    googleRoute.getPolyline()
            );

            route.setDuration(
                    googleRoute.getDuration()
            );

            route.setTransportTypeList(
                    List.of(transportType)
            );

            route.setLocationList(
                    List.of(
                            googleRoute.getStartAddress(),
                            googleRoute.getEndAddress()
                    )
            );

            return routeRepository.save(route);

        } catch (Exception e) {

            throw new RuntimeException(
                    "Failed to create Google Maps route",
                    e
            );
        }
    }

    @Transactional(readOnly = true)
    public Route getRouteById(Long id) {

        Route route = routeRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Route not found"));

        route.getLocationList().size();

        return route;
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

    @Transactional
    public void recalculateRouteEmissions(Route route,
                                          int participants) {

        if (route == null || participants <= 0) {
            return;
        }

        if (route.getTransportTypeList() == null ||
                route.getTransportTypeList().isEmpty()) {
            return;
        }

        TransportType transportType =
                route.getTransportTypeList().get(0);

        if (transportType != TransportType.CARPOOL) {
            return;
        }

        double distance = route.getDistanceKm();

        double baseline = co2Service.calculateBaseline(
                distance,
                participants
        );

        double actual = co2Service.calculateActual(
                distance,
                transportType,
                participants
        );

        double savings = co2Service.calculateSavings(
                baseline,
                actual
        );

        route.setBaselineEmissionKg(baseline);
        route.setActualEmissionKg(actual);
        route.setSavedEmissionKg(savings);

        routeRepository.save(route);
    }

    @Transactional
    public Route save(Route route) {

        return routeRepository.save(route);
    }
}
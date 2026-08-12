package kdg.be.com.integration4.service;

import kdg.be.com.integration4.controller.exceptions.ExternalServiceException;
import kdg.be.com.integration4.controller.exceptions.ResourceNotFoundException;
import kdg.be.com.integration4.controller.exceptions.ValidationException;
import kdg.be.com.integration4.domain.Route;
import kdg.be.com.integration4.domain.enums.TransportType;
import kdg.be.com.integration4.repository.RouteRepository;
import kdg.be.com.integration4.service.client.TransitClient;
import kdg.be.com.integration4.service.google.DistanceParser;
import kdg.be.com.integration4.service.google.GoogleTransportMapper;
import kdg.be.com.integration4.service.google.RouteMapper;
import kdg.be.com.integration4.webapi.dto.analytics.Co2ResultDto;
import kdg.be.com.integration4.webapi.dto.googlemaps.RouteResponseDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClientException;

@Service
public class RouteService {

    private final RouteRepository routeRepository;
    private final Co2Service co2Service;
    private final TransitClient transitClient;
    private final RouteMapper routeMapper;
    private final GoogleTransportMapper googleTransportMapper;
    private final DistanceParser distanceParser;

    public RouteService(RouteRepository routeRepository,
                        Co2Service co2Service,
                        TransitClient transitClient,
                        RouteMapper routeMapper,
                        GoogleTransportMapper googleTransportMapper,
                        DistanceParser distanceParser) {

        this.routeRepository = routeRepository;
        this.co2Service = co2Service;
        this.transitClient = transitClient;
        this.routeMapper = routeMapper;
        this.googleTransportMapper = googleTransportMapper;
        this.distanceParser = distanceParser;
    }

    @Transactional
    public Route createRoute(double fromLat,
                             double fromLon,
                             double toLat,
                             double toLon,
                             int participants,
                             TransportType transportType) {

        Route route = new Route();

        if (participants <= 0) {
            throw new ValidationException("Participants must be greater than 0.");
        }
        if (transportType == null) {
            throw new ValidationException("Transport type is required.");
        }
        try {
            String mode = googleTransportMapper.toGoogleMode(transportType);
            RouteResponseDto googleRoute = transitClient.getRoute(
                    fromLat + "," + fromLon,
                    toLat + "," + toLon,
                    mode
            );
            double distance = distanceParser.parseKm(
                    googleRoute.distance()
            );
            updateEmissions(
                    route,
                    distance,
                    participants,
                    transportType
            );
            routeMapper.updateRoute(
                    route,
                    googleRoute,
                    distance,
                    fromLat,
                    fromLon,
                    toLat,
                    toLon,
                    transportType
            );
            return routeRepository.save(route);
        } catch (WebClientException e) {
            throw new ExternalServiceException("Could not reach Google Maps API: " + e.getMessage());
        } catch (NumberFormatException e) {
            throw new ValidationException("Could not parse distance from Google Maps response: " + e.getMessage());
        }
    }



    @Transactional(readOnly = true)
    public Route getRouteById(Long id) {
        Route route = routeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Route not found."));

        if (route.getLocationList() != null) {
            route.getLocationList().size();
        }

        if (route.getTransportTypeList() != null) {
            route.getTransportTypeList().size();
        }

        if (route.getTransitSteps() != null) {
            route.getTransitSteps().size();
        }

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

        if (route.getTransportTypeList() == null
                || route.getTransportTypeList().isEmpty()) {
            return;
        }

        TransportType transportType = route.getTransportTypeList().getFirst();

        double distance = route.getDistanceKm() != null ? route.getDistanceKm() : 0.0;

        updateEmissions(
                route,
                distance,
                participants,
                transportType
        );

        routeRepository.save(route);
    }

    @Transactional
    public Route save(Route route) {
        return routeRepository.save(route);
    }

    private void updateEmissions(Route route,
                                 double distance,
                                 int participants,
                                 TransportType transportType) {

        double baseline = co2Service.calculateBaseline(distance, participants);

        double actual = co2Service.calculateActual(
                distance,
                transportType,
                participants
        );

        double savings = co2Service.calculateSavings(baseline, actual);

        route.setBaselineEmissionKg(baseline);
        route.setActualEmissionKg(actual);
        route.setSavedEmissionKg(savings);
    }
}
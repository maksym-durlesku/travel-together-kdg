package kdg.be.com.integration4.service;

import kdg.be.com.integration4.controller.exceptions.ExternalServiceException;
import kdg.be.com.integration4.controller.exceptions.ResourceNotFoundException;
import kdg.be.com.integration4.controller.exceptions.ValidationException;
import kdg.be.com.integration4.domain.Route;
import kdg.be.com.integration4.domain.RouteTransitStep;
import kdg.be.com.integration4.domain.enums.TransportType;
import kdg.be.com.integration4.repository.RouteRepository;
import kdg.be.com.integration4.webapi.dto.analytics.Co2ResultDto;
import kdg.be.com.integration4.webapi.dto.googlemaps.RouteResponseDto;
import kdg.be.com.integration4.webapi.dto.googlemaps.TransitStepDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;
import tools.jackson.core.JacksonException;

import java.util.ArrayList;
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
            throw new ValidationException("Participants must be greater than 0.");
        }

        if (transportType == null) {
            throw new ValidationException("Transport type is required.");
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

            double distance = parseDistanceKm(googleRoute.getDistance());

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

            route.setEncodedPolyline(googleRoute.getPolyline());
            route.setDuration(googleRoute.getDuration());

            setTransportTypeList(route, transportType);

            setLocationList(
                    route,
                    googleRoute.getStartAddress(),
                    googleRoute.getEndAddress()
            );

            setTransitSteps(
                    route,
                    googleRoute.getTransitSteps()
            );

            return routeRepository.save(route);

        } catch (ExternalServiceException e) {
            throw e;
        } catch (RestClientException e) {
            throw new ExternalServiceException("Could not reach Google Maps API: " + e.getMessage());
        } catch (JacksonException e) {
            throw new ExternalServiceException("Invalid response from Google Maps API: " + e.getMessage());
        } catch (NumberFormatException e) {
            throw new ValidationException("Could not parse distance from Google Maps response: " + e.getMessage());
        }
    }

    private double parseDistanceKm(String distanceText) {

        if (distanceText == null || distanceText.isBlank()) {
            return 0.0;
        }

        return Double.parseDouble(
                distanceText
                        .replace(" km", "")
                        .replace("km", "")
                        .replace(",", ".")
                        .trim()
        );
    }

    private void setTransportTypeList(Route route,
                                      TransportType transportType) {

        if (route.getTransportTypeList() == null) {
            route.setTransportTypeList(new ArrayList<>());
        } else {
            route.getTransportTypeList().clear();
        }

        route.getTransportTypeList().add(transportType);
    }

    private void setLocationList(Route route,
                                 String startAddress,
                                 String endAddress) {

        if (route.getLocationList() == null) {
            route.setLocationList(new ArrayList<>());
        } else {
            route.getLocationList().clear();
        }

        route.getLocationList().add(
                startAddress != null ? startAddress : ""
        );

        route.getLocationList().add(
                endAddress != null ? endAddress : ""
        );
    }

    private void setTransitSteps(Route route,
                                 List<TransitStepDto> transitDtos) {

        if (route.getTransitSteps() == null) {
            route.setTransitSteps(new ArrayList<>());
        } else {
            route.getTransitSteps().clear();
        }

        if (transitDtos == null) {
            return;
        }

        for (TransitStepDto step : transitDtos) {

            RouteTransitStep transitStep =
                    new RouteTransitStep(
                            step.getTravelMode(),
                            step.getVehicle(),
                            step.getLine(),
                            step.getDepartureStop(),
                            step.getArrivalStop(),
                            step.getDuration(),
                            step.getNumStops(),
                            step.getDepartureTime(),
                            step.getArrivalTime()
                    );

            route.getTransitSteps().add(transitStep);
        }
    }

    @Transactional(readOnly = true)
    public Route getRouteById(Long id) {

        Route route = routeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Route not found."));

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

        if (route.getTransportTypeList() == null ||
                route.getTransportTypeList().isEmpty()) {
            return;
        }

        TransportType transportType =
                route.getTransportTypeList().get(0);


        double distance = route.getDistanceKm() != null
                ? route.getDistanceKm()
                : 0.0;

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
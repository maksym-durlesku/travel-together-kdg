package kdg.be.com.integration4.service.google;

import kdg.be.com.integration4.controller.exceptions.ExternalServiceException;
import kdg.be.com.integration4.webapi.dto.googlemaps.RouteResponseDto;
import kdg.be.com.integration4.webapi.dto.googlemaps.TransitStepDto;
import kdg.be.com.integration4.webapi.dto.googlemaps.response.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class GoogleRouteMapper {

    private static final Logger LOGGER = LoggerFactory.getLogger(GoogleRouteMapper.class);

    public RouteResponseDto toRouteResponse(GoogleDirectionsResponseDto response) {

        GoogleRouteDto googleRoute = response.routes().getFirst();

        if (googleRoute.legs() == null || googleRoute.legs().isEmpty()) {
            throw new ExternalServiceException("Google Maps returned a route without legs.");
        }

        GoogleLegDto leg = googleRoute.legs().getFirst();

        if (leg.distance() == null || leg.distance().value() == null) {
            throw new ExternalServiceException("Google Maps returned a route without a distance.");
        }

        return new RouteResponseDto(
                safeString(leg.distance().text()),
                leg.distance().value(),
                leg.duration() != null ? safeString(leg.duration().text()) : "",
                safeString(leg.startAddress()),
                safeString(leg.endAddress()),
                googleRoute.overviewPolyline() != null
                        ? safeString(googleRoute.overviewPolyline().points())
                        : "",
                mapTransitSteps(leg.steps())
        );
    }

    private List<TransitStepDto> mapTransitSteps(List<GoogleStepDto> googleSteps) {

        List<TransitStepDto> transitSteps = new ArrayList<>();

        if (googleSteps == null) {
            return transitSteps;
        }

        for (GoogleStepDto step : googleSteps) {

            if (step == null) {
                continue;
            }

            LOGGER.info("Travel mode: {}", step.travelMode());

            if ("TRANSIT".equals(step.travelMode())) {
                transitSteps.add(parseTransitStep(step));
            }
        }

        return transitSteps;
    }

    private TransitStepDto parseTransitStep(GoogleStepDto step) {

        GoogleTransitDetailsDto transit = step.transitDetails();

        if (transit == null) {
            throw new ExternalServiceException("Transit step does not contain transit details.");
        }

        String rawVehicle = "";

        if (transit.line() != null && transit.line().vehicle() != null) {
            rawVehicle = safeString(transit.line().vehicle().type());
        }

        return new TransitStepDto(
                "TRANSIT",
                formatVehicleType(rawVehicle),
                transit.line() != null ? safeString(transit.line().shortName()) : "",
                transit.departureStop() != null ? safeString(transit.departureStop().name()) : "",
                transit.arrivalStop() != null ? safeString(transit.arrivalStop().name()) : "",
                step.duration() != null ? safeString(step.duration().text()) : "",
                transit.numStops() != null ? transit.numStops() : 0,
                extractTime(transit.departureTime()),
                extractTime(transit.arrivalTime())
        );
    }

    private String extractTime(GoogleTimeDto time) {

        if (time == null) {
            return "";
        }

        if (time.text() != null && !time.text().isBlank()) {
            return time.text();
        }

        return time.value() != null
                ? String.valueOf(time.value())
                : "";
    }

    private String formatVehicleType(String type) {

        if (type == null || type.isBlank()) {
            return "UNKNOWN";
        }

        return switch (type) {
            case "HIGH_SPEED_TRAIN",
                 "HEAVY_RAIL",
                 "COMMUTER_TRAIN",
                 "LONG_DISTANCE_TRAIN" -> "TRAIN";
            case "SUBWAY" -> "METRO";
            case "BUS" -> "BUS";
            case "TRAM" -> "TRAM";
            default -> type.replace("_", " ");
        };
    }

    private String safeString(String value) {
        return value != null ? value : "";
    }
}

package kdg.be.com.integration4.service;

import kdg.be.com.integration4.controller.exceptions.ExternalServiceException;
import kdg.be.com.integration4.webapi.dto.googlemaps.RouteResponseDto;
import kdg.be.com.integration4.webapi.dto.googlemaps.TransitStepDto;
import kdg.be.com.integration4.webapi.dto.googlemaps.response.GoogleDirectionsResponseDto;
import kdg.be.com.integration4.webapi.dto.googlemaps.response.GoogleLegDto;
import kdg.be.com.integration4.webapi.dto.googlemaps.response.GoogleRouteDto;
import kdg.be.com.integration4.webapi.dto.googlemaps.response.GoogleStepDto;
import kdg.be.com.integration4.webapi.dto.googlemaps.response.GoogleTimeDto;
import kdg.be.com.integration4.webapi.dto.googlemaps.response.GoogleTransitDetailsDto;
import kdg.be.com.integration4.webapi.dto.googlemaps.response.GoogleVehicleDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.ArrayList;
import java.util.List;

@Service
public class GoogleMapsService {

    private static final Logger LOGGER = LoggerFactory.getLogger(GoogleMapsService.class);

    private static final String DIRECTIONS_API_URL = "https://maps.googleapis.com/maps/api/directions/json";

    private final String apiKey;
    private final RestTemplate restTemplate;

    public GoogleMapsService(@Value("${google.maps.api-key}") String apiKey) {
        this.apiKey = apiKey;
        this.restTemplate = new RestTemplate();
    }

    public RouteResponseDto getRoute(
            String origin,
            String destination,
            String mode
    ) {

        String url = UriComponentsBuilder
                .fromUriString(DIRECTIONS_API_URL)
                .queryParam("origin", origin)
                .queryParam("destination", destination)
                .queryParam("mode", mode)
                .queryParam("key", apiKey)
                .build()
                .toUriString();

        GoogleDirectionsResponseDto response = restTemplate.getForObject(url,GoogleDirectionsResponseDto.class);
        validateResponse(response);
        GoogleRouteDto googleRoute = response.routes().getFirst();
        if (googleRoute.legs() == null || googleRoute.legs().isEmpty()) {
            throw new ExternalServiceException(
                    "Google Maps returned a route without legs."
            );
        }

        GoogleLegDto leg = googleRoute.legs().getFirst();

        String distance = leg.distance() != null? safeString(leg.distance().text()): "";
        String duration = leg.duration() != null? safeString(leg.duration().text()): "";
        String startAddress = safeString(leg.startAddress());
        String endAddress = safeString(leg.endAddress());
        String polyline =googleRoute.overviewPolyline() != null? safeString(googleRoute.overviewPolyline().points()): "";
        List<TransitStepDto> transitSteps =mapTransitSteps(leg.steps());

        return new RouteResponseDto(
                distance,
                duration,
                startAddress,
                endAddress,
                polyline,
                transitSteps
        );
    }

    private void validateResponse(
            GoogleDirectionsResponseDto response
    ) {
        if (response == null) {
            throw new ExternalServiceException("Google Maps API returned an empty response.");
        }
        if (!"OK".equals(response.status())) {
            throw new ExternalServiceException("Google Maps API error: " +safeString(response.status())
            );
        }
        if (response.routes() == null || response.routes().isEmpty()) {
            throw new ExternalServiceException("No routes found.");
        }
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

            if ("TRANSIT".equals(step.travelMode())) {transitSteps.add(parseTransitStep(step));
            }
        }

        return transitSteps;
    }

    private TransitStepDto parseTransitStep(
            GoogleStepDto step
    ) {
        GoogleTransitDetailsDto transit =
                step.transitDetails();

        if (transit == null) {
            throw new ExternalServiceException("Transit step does not contain transit details.");
        }

        String rawVehicle = "";

        if (transit.line() != null) {GoogleVehicleDto vehicle = transit.line().vehicle();

            if (vehicle != null) {rawVehicle = safeString(vehicle.type());
            }
        }

        String vehicle = formatVehicleType(rawVehicle);
        String line = transit.line() != null ? safeString(transit.line().shortName()) : "";
        String departureStop = transit.departureStop() != null ? safeString(transit.departureStop().name()) : "";
        String arrivalStop = transit.arrivalStop() != null ? safeString(transit.arrivalStop().name()) : "";
        String duration = step.duration() != null ? safeString(step.duration().text()) : "";
        int numStops = transit.numStops() != null ? transit.numStops() : 0;
        String departureTime = extractTime(transit.departureTime());
        String arrivalTime = extractTime(transit.arrivalTime());

        LOGGER.info(
                "Transit step: {} -> {} | {} -> {}",
                departureStop,
                arrivalStop,
                departureTime,
                arrivalTime
        );

        return new TransitStepDto(
                "TRANSIT",
                vehicle,
                line,
                departureStop,
                arrivalStop,
                duration,
                numStops,
                departureTime,
                arrivalTime
        );
    }

    private String extractTime(GoogleTimeDto time) {
        if (time == null) {
            return "";
        }

        if (time.text() != null && !time.text().isBlank()) {
            return time.text();
        }

        return time.value() != null ? String.valueOf(time.value()) : "";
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
package kdg.be.com.integration4.service;

import kdg.be.com.integration4.controller.exceptions.ExternalServiceException;
import kdg.be.com.integration4.webapi.dto.googlemaps.RouteResponseDto;
import kdg.be.com.integration4.webapi.dto.googlemaps.TransitStepDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;

@Service
public class GoogleMapsService {

    private static final Logger LOGGER = LoggerFactory.getLogger(GoogleMapsService.class);

    private final String apiKey;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public GoogleMapsService(ObjectMapper objectMapper,
                             @Value("${google.maps.api-key}") String apiKey) {
        this.restTemplate = new RestTemplate();
        this.objectMapper = objectMapper;
        this.apiKey = apiKey;
    }

    public RouteResponseDto getRoute(String origin,
                                     String destination,
                                     String mode) throws RestClientException, JacksonException, ExternalServiceException {

        String url = UriComponentsBuilder
                .fromUriString("https://maps.googleapis.com/maps/api/directions/json")
                .queryParam("origin", origin)
                .queryParam("destination", destination)
                .queryParam("mode", mode)
                .queryParam("key", apiKey)
                .build()
                .toUriString();

        String response =
                restTemplate.getForObject(url, String.class);

        JsonNode root =
                objectMapper.readTree(response);

        String status =
                root.path("status").asText();

        if (!"OK".equals(status)) {

            throw new ExternalServiceException(
                    "Google Maps API error: " + status
            );
        }

        JsonNode routes = root.path("routes");

        if (routes.isEmpty()) {
            throw new ExternalServiceException("No routes found");
        }

        JsonNode route = routes.get(0);

        JsonNode leg = route
                .path("legs")
                .get(0);

        String distance = leg
                .path("distance")
                .path("text")
                .asText();

        String duration = leg
                .path("duration")
                .path("text")
                .asText();

        String startAddress = leg
                .path("start_address")
                .asText();

        String endAddress = leg
                .path("end_address")
                .asText();

        String polyline = route
                .path("overview_polyline")
                .path("points")
                .asText();

        List<TransitStepDto> transitSteps =
                new ArrayList<>();

        JsonNode steps = leg.path("steps");

        for (JsonNode step : steps) {

            String travelMode =
                    step.path("travel_mode")
                            .asText();

            LOGGER.info("Travel mode: {}", travelMode);

            if ("TRANSIT".equals(travelMode)) {

                transitSteps.add(
                        parseTransitStep(step)
                );
            }

        }

        return new RouteResponseDto(
                distance,
                duration,
                startAddress,
                endAddress,
                polyline,
                transitSteps
        );
    }

    private TransitStepDto parseTransitStep(JsonNode step) {

        JsonNode transit =
                step.path("transit_details");

        String rawVehicle =
                transit.path("line")
                        .path("vehicle")
                        .path("type")
                        .asText();

        String vehicle =
                formatVehicleType(rawVehicle);

        String line =
                transit.path("line")
                        .path("short_name")
                        .asText("");

        String departureStop =
                transit.path("departure_stop")
                        .path("name")
                        .asText();

        String arrivalStop =
                transit.path("arrival_stop")
                        .path("name")
                        .asText();

        String durationText =
                step.path("duration")
                        .path("text")
                        .asText();

        int numStops =
                transit.path("num_stops")
                        .asInt(0);

        String departureTime = "";

        if (transit.has("departure_time")) {

            JsonNode departureNode =
                    transit.path("departure_time");

            departureTime =
                    departureNode.path("text").asText();

            if (departureTime.isBlank()) {
                departureTime =
                        departureNode.path("value").asText();
            }
        }

        String arrivalTime = "";

        if (transit.has("arrival_time")) {

            JsonNode arrivalNode =
                    transit.path("arrival_time");

            arrivalTime =
                    arrivalNode.path("text").asText();

            if (arrivalTime.isBlank()) {
                arrivalTime =
                        arrivalNode.path("value").asText();
            }
        }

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
                durationText,
                numStops,
                departureTime,
                arrivalTime
        );
    }

    private TransitStepDto parseWalkingStep(JsonNode step) {

        String durationText =
                step.path("duration")
                        .path("text")
                        .asText();

        return new TransitStepDto(
                "WALKING",
                "WALK",
                "",
                "",
                "",
                durationText,
                0,
                "",
                ""
        );
    }

    private String formatVehicleType(String type) {

        return switch (type) {

            case "HIGH_SPEED_TRAIN" -> "TRAIN";
            case "HEAVY_RAIL" -> "TRAIN";
            case "COMMUTER_TRAIN" -> "TRAIN";
            case "LONG_DISTANCE_TRAIN" -> "TRAIN";

            case "SUBWAY" -> "METRO";

            case "BUS" -> "BUS";

            case "TRAM" -> "TRAM";

            default -> type.replace("_", " ");
        };
    }
}
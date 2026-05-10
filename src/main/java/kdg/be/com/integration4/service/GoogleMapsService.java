package kdg.be.com.integration4.service;

import kdg.be.com.integration4.webapi.dto.googlemaps.RouteResponseDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class GoogleMapsService {

    @Value("${google.maps.api-key}")
    private String apiKey;

    private final RestTemplate restTemplate;

    public GoogleMapsService() {
        this.restTemplate = new RestTemplate();
    }

    public RouteResponseDto getRoute(String origin,
                                     String destination,
                                     String mode) throws Exception {

        String url = String.format(
                "https://maps.googleapis.com/maps/api/directions/json?origin=%s&destination=%s&mode=%s&key=%s",
                origin,
                destination,
                mode,
                apiKey
        );

        String response = restTemplate.getForObject(url, String.class);

        ObjectMapper mapper = new ObjectMapper();

        JsonNode root = mapper.readTree(response);

        JsonNode route = root
                .get("routes")
                .get(0);

        JsonNode leg = route
                .get("legs")
                .get(0);

        String distance = leg
                .get("distance")
                .get("text")
                .asText();

        String duration = leg
                .get("duration")
                .get("text")
                .asText();

        String startAddress = leg
                .get("start_address")
                .asText();

        String endAddress = leg
                .get("end_address")
                .asText();

        String polyline = route
                .get("overview_polyline")
                .get("points")
                .asText();

        return new RouteResponseDto(
                distance,
                duration,
                startAddress,
                endAddress,
                polyline
        );
    }
}
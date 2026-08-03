package kdg.be.com.integration4.service;

import kdg.be.com.integration4.controller.exceptions.ExternalServiceException;
import kdg.be.com.integration4.service.client.TransitClient;
import kdg.be.com.integration4.service.google.GoogleRouteMapper;
import kdg.be.com.integration4.service.validator.GoogleResponseValidator;
import kdg.be.com.integration4.webapi.dto.googlemaps.RouteResponseDto;
import kdg.be.com.integration4.webapi.dto.googlemaps.response.GoogleDirectionsResponseDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientException;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class GoogleMapsService implements TransitClient {


    private static final String DIRECTIONS_API_URL = "https://maps.googleapis.com/maps/api/directions/json";

    private final String apiKey;
    private final WebClient webClient;
    private final GoogleRouteMapper googleRouteMapper;
    private final GoogleResponseValidator googleResponseValidator;

    public GoogleMapsService(
            @Value("${google.maps.api-key}") String apiKey,
            WebClient webClient,
            GoogleRouteMapper googleRouteMapper,
            GoogleResponseValidator googleResponseValidator
    ) {

        this.apiKey = apiKey;
        this.webClient = webClient;
        this.googleRouteMapper = googleRouteMapper;
        this.googleResponseValidator = googleResponseValidator;
    }

    @Override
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

        try {

            GoogleDirectionsResponseDto response =
                    webClient
                            .get()
                            .uri(url)
                            .retrieve()
                            .bodyToMono(GoogleDirectionsResponseDto.class)
                            .block();

            googleResponseValidator.validate(response);

            return googleRouteMapper.toRouteResponse(response);

        } catch (WebClientException e) {

            throw new ExternalServiceException(
                    "Could not reach Google Maps API: " + e.getMessage()
            );
        }
    }

}
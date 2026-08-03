package kdg.be.com.integration4.service.client;

import kdg.be.com.integration4.webapi.dto.googlemaps.RouteResponseDto;

public interface TransitClient {

    RouteResponseDto getRoute(
            String origin,
            String destination,
            String mode
    );
}
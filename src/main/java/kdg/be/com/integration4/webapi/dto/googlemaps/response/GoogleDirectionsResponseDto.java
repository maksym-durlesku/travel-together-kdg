package kdg.be.com.integration4.webapi.dto.googlemaps.response;

import java.util.List;

public record GoogleDirectionsResponseDto(
        String status,
        List<GoogleRouteDto> routes
) {
}
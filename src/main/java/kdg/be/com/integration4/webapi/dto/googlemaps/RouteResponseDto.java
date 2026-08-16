package kdg.be.com.integration4.webapi.dto.googlemaps;

import java.util.List;

public record RouteResponseDto(
        String distance,
        long distanceMeters,
        String duration,
        String startAddress,
        String endAddress,
        String polyline,
        List<TransitStepDto> transitSteps
) {}

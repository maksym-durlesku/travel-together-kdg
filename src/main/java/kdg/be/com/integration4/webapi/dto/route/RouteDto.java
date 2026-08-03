package kdg.be.com.integration4.webapi.dto.route;

import java.util.List;

public record RouteDto(
        Long id,
        Double distanceKm,
        Double baselineEmissionKg,
        Double actualEmissionKg,
        Double savedEmissionKg,
        String duration,
        List<String> locationList,
        List<String> timeList,
        List<String> transportTypes,
        List<RouteTransitStepDto> transitSteps
) {
}
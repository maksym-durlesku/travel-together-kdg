package kdg.be.com.integration4.webapi.dto.route;

public record RouteTransitStepDto(
        String mode,
        String vehicle,
        String line,
        String departureStop,
        String arrivalStop,
        String duration,
        Integer stops,
        String departureTime,
        String arrivalTime
) {
}
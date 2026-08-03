package kdg.be.com.integration4.webapi.dto.googlemaps;

public record TransitStepDto(
        String travelMode,
        String vehicle,
        String line,
        String departureStop,
        String arrivalStop,
        String duration,
        int numStops,
        String departureTime,
        String arrivalTime
) {}
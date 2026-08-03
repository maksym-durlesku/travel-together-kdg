package kdg.be.com.integration4.webapi.dto.analytics;

public record Co2ResultDto(
        double distanceKm,
        double baselineKg,
        double actualKg,
        double savedKg
) {}
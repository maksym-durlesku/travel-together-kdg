package kdg.be.com.integration4.webapi.dto.analytics;

public record Co2PerUserDto(
        Long userId,
        String name,
        double totalSavedKg
) {}
package kdg.be.com.integration4.webapi.dto.analytics;

public record Co2PerActivityDto(
        String activityName,
        double totalSavedKg
) {}
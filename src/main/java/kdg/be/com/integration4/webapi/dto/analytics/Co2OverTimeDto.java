package kdg.be.com.integration4.webapi.dto.analytics;

public record Co2OverTimeDto(
        String period,
        double baseline,
        double actual,
        int eventsCount,
        int usersCount
) {}
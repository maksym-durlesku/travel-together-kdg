package kdg.be.com.integration4.webapi.dto.analytics;

import java.util.List;

public record UserAnalyticsDto(
        int createdTrips,
        int joinedTrips,
        double totalCo2Saved,
        List<UserCo2ChartDto> co2Chart
) {}
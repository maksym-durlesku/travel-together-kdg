package kdg.be.com.integration4.webapi.dto.analytics;

public record AdminAnalyticsDto(
        String mostPopularTransport,
        String leastPopularTransport,
        double averageGroupSize,
        double totalCo2Saved,
        String mostPopularActivity,
        String peakTime
) {}
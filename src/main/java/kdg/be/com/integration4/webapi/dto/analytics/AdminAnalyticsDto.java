package kdg.be.com.integration4.webapi.dto.analytics;

public class AdminAnalyticsDto {

    private String mostPopularTransport;
    private String leastPopularTransport;
    private double averageGroupSize;
    private double totalCo2Saved;
    private String mostPopularActivity;
    private String peakTime;

    public AdminAnalyticsDto(String mostPopularTransport,
                             String leastPopularTransport,
                             double averageGroupSize,
                             double totalCo2Saved,
                             String mostPopularActivity,
                             String peakTime) {
        this.mostPopularTransport = mostPopularTransport;
        this.leastPopularTransport = leastPopularTransport;
        this.averageGroupSize = averageGroupSize;
        this.totalCo2Saved = totalCo2Saved;
        this.mostPopularActivity = mostPopularActivity;
        this.peakTime = peakTime;
    }

    public String getMostPopularTransport() {
        return mostPopularTransport;
    }

    public String getLeastPopularTransport() {
        return leastPopularTransport;
    }

    public double getAverageGroupSize() {
        return averageGroupSize;
    }

    public double getTotalCo2Saved() {
        return totalCo2Saved;
    }

    public String getMostPopularActivity() {
        return mostPopularActivity;
    }

    public String getPeakTime() {
        return peakTime;
    }
}
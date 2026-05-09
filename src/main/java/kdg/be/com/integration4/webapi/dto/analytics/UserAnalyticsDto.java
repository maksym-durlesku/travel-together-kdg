package kdg.be.com.integration4.webapi.dto.analytics;

import java.util.List;

public class UserAnalyticsDto {

    private int createdTrips;
    private int joinedTrips;
    private double totalCo2Saved;
    private List<UserCo2ChartDto> co2Chart;

    public UserAnalyticsDto(int createdTrips,
                            int joinedTrips,
                            double totalCo2Saved,
                            List<UserCo2ChartDto> co2Chart) {
        this.createdTrips = createdTrips;
        this.joinedTrips = joinedTrips;
        this.totalCo2Saved = totalCo2Saved;
        this.co2Chart = co2Chart;
    }

    public int getCreatedTrips() {
        return createdTrips;
    }

    public int getJoinedTrips() {
        return joinedTrips;
    }

    public double getTotalCo2Saved() {
        return totalCo2Saved;
    }

    public List<UserCo2ChartDto> getCo2Chart() {
        return co2Chart;
    }
}
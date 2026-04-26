package kdg.be.com.integration4.webapi.dto.analytics;

public class UserAnalyticsDto {

    private int createdTrips;
    private int joinedTrips;
    private double totalCo2Saved;

    public UserAnalyticsDto(int createdTrips, int joinedTrips, double totalCo2Saved) {
        this.createdTrips = createdTrips;
        this.joinedTrips = joinedTrips;
        this.totalCo2Saved = totalCo2Saved;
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
}
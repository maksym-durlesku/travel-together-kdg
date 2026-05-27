package kdg.be.com.integration4.webapi.dto.googlemaps;

import java.util.List;

public class RouteResponseDto {

    private String distance;
    private String duration;
    private String startAddress;
    private String endAddress;
    private String polyline;
    private List<TransitStepDto> transitSteps;

    public RouteResponseDto(String distance,
                            String duration,
                            String startAddress,
                            String endAddress,
                            String polyline,
                            List<TransitStepDto> transitSteps) {

        this.distance = distance;
        this.duration = duration;
        this.startAddress = startAddress;
        this.endAddress = endAddress;
        this.polyline = polyline;
        this.transitSteps = transitSteps;
    }

    public String getDistance() {
        return distance;
    }

    public String getDuration() {
        return duration;
    }

    public String getStartAddress() {
        return startAddress;
    }

    public String getEndAddress() {
        return endAddress;
    }

    public String getPolyline() {
        return polyline;
    }

    public List<TransitStepDto> getTransitSteps() {
        return transitSteps;
    }
}
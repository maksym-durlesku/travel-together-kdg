package kdg.be.com.integration4.webapi.dto.googlemaps;

public class RouteResponseDto {

    private String distance;
    private String duration;
    private String startAddress;
    private String endAddress;
    private String polyline;

    public RouteResponseDto() {
    }

    public RouteResponseDto(String distance, String duration,
                            String startAddress,
                            String endAddress,
                            String polyline) {
        this.distance = distance;
        this.duration = duration;
        this.startAddress = startAddress;
        this.endAddress = endAddress;
        this.polyline = polyline;
    }

    public String getDistance() {
        return distance;
    }

    public void setDistance(String distance) {
        this.distance = distance;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getStartAddress() {
        return startAddress;
    }

    public void setStartAddress(String startAddress) {
        this.startAddress = startAddress;
    }

    public String getEndAddress() {
        return endAddress;
    }

    public void setEndAddress(String endAddress) {
        this.endAddress = endAddress;
    }

    public String getPolyline() {
        return polyline;
    }

    public void setPolyline(String polyline) {
        this.polyline = polyline;
    }
}
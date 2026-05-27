package kdg.be.com.integration4.webapi.dto.googlemaps;

public class TransitStepDto {

    private String travelMode;
    private String vehicle;
    private String line;
    private String departureStop;
    private String arrivalStop;
    private String duration;
    private int numStops;
    private String departureTime;
    private String arrivalTime;

    public TransitStepDto(String travelMode, String vehicle, String line, String departureStop, String arrivalStop, String duration, int numStops, String departureTime, String arrivalTime) {
        this.travelMode = travelMode;
        this.vehicle = vehicle;
        this.line = line;
        this.departureStop = departureStop;
        this.arrivalStop = arrivalStop;
        this.duration = duration;
        this.numStops = numStops;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
    }

    public String getTravelMode() {
        return travelMode;
    }

    public String getVehicle() {
        return vehicle;
    }

    public String getLine() {
        return line;
    }

    public String getDepartureStop() {
        return departureStop;
    }

    public String getArrivalStop() {
        return arrivalStop;
    }

    public String getDuration() {
        return duration;
    }

    public int getNumStops() {
        return numStops;
    }

    public String getDepartureTime() {
        return departureTime;
    }

    public String getArrivalTime() {
        return arrivalTime;
    }
}
package kdg.be.com.integration4.webapi.dto.analytics;

public class Co2ResultDto {

    private double distanceKm;
    private double baselineKg;
    private double actualKg;
    private double savedKg;

    public Co2ResultDto(double distanceKm,
                        double baselineKg,
                        double actualKg,
                        double savedKg) {
        this.distanceKm = distanceKm;
        this.baselineKg = baselineKg;
        this.actualKg = actualKg;
        this.savedKg = savedKg;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public double getBaselineKg() {
        return baselineKg;
    }

    public double getActualKg() {
        return actualKg;
    }

    public double getSavedKg() {
        return savedKg;
    }
}
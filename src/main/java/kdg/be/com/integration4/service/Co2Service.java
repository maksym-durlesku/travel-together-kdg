package kdg.be.com.integration4.service;

import kdg.be.com.integration4.domain.enums.TransportType;
import org.springframework.stereotype.Service;

@Service
public class Co2Service {

    // CO2 emission factors (EU average):
    // Car: 120g CO2/km
    // Public transport: 40g CO2/km
    // Walking/Cycling: 0
    // Carpool: one car shared (total emission same as one car)
    private static final double CAR_KG_PER_KM = 0.120;
    private static final double PUBLIC_TRANSPORT_KG_PER_KM = 0.040;

    public double calculateBaseline(double distanceKm, int participants) {
        if (distanceKm <= 0 || participants <= 0) return 0.0;

        return distanceKm * CAR_KG_PER_KM * participants;
    }

    public double calculateActual(double distanceKm,
                                  TransportType transportType,
                                  int participants) {

        if (distanceKm <= 0 || participants <= 0 || transportType == null) {
            return 0.0;
        }

        return switch (transportType) {
            case WALK -> 0.0;
            case CYCLE -> 0.0;
            case PUBLIC_TRANSPORT -> distanceKm * PUBLIC_TRANSPORT_KG_PER_KM * participants;
            case CARPOOL -> distanceKm * CAR_KG_PER_KM;
            default -> 0.0;
        };
    }

    public double calculateSavings(double baseline, double actual) {
        return Math.max(0.0, baseline - actual);
    }
}
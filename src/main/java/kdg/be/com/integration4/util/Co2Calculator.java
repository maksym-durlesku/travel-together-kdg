package kdg.be.com.integration4.util;

import kdg.be.com.integration4.domain.enums.TransportType;

public class Co2Calculator {

    private static final double CAR_KG_PER_KM = 0.120;
    private static final double PUBLIC_TRANSPORT_KG_PER_KM = 0.040;

    public static double calculateBaseline(double distanceKm, int participants) {
        if (distanceKm <= 0 || participants <= 0) return 0.0;

        return distanceKm * CAR_KG_PER_KM * participants;
    }

    public static double calculateActual(double distanceKm,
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
        };
    }

    public static double calculateSavings(double baseline, double actual) {
        return Math.max(0.0, baseline - actual);
    }
}
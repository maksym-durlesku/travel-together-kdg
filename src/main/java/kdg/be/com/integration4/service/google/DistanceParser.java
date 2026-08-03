package kdg.be.com.integration4.service.google;

import org.springframework.stereotype.Component;

@Component
public class DistanceParser {

    public double parseKm(String distanceText) {

        if (distanceText == null || distanceText.isBlank()) {
            return 0.0;
        }

        return Double.parseDouble(
                distanceText
                        .replace(" km", "")
                        .replace("km", "")
                        .replace(",", ".")
                        .trim()
        );
    }
}
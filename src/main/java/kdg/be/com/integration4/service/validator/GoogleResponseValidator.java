package kdg.be.com.integration4.service.validator;

import kdg.be.com.integration4.controller.exceptions.ExternalServiceException;
import kdg.be.com.integration4.webapi.dto.googlemaps.response.GoogleDirectionsResponseDto;
import org.springframework.stereotype.Component;

@Component
public class GoogleResponseValidator {

    public void validate(GoogleDirectionsResponseDto response) {

        if (response == null) {
            throw new ExternalServiceException(
                    "Google Maps API returned an empty response."
            );
        }

        if (!"OK".equals(response.status())) {
            throw new ExternalServiceException(
                    "Google Maps API error: " + response.status()
            );
        }

        if (response.routes() == null || response.routes().isEmpty()) {
            throw new ExternalServiceException(
                    "No routes found."
            );
        }
    }
}
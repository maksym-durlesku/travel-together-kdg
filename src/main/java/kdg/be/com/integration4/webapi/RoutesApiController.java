package kdg.be.com.integration4.webapi;

import kdg.be.com.integration4.service.GoogleMapsService;
import kdg.be.com.integration4.webapi.dto.googlemaps.RouteResponseDto;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/routes")
public class RoutesApiController {

    private final GoogleMapsService googleMapsService;

    public RoutesApiController(
            GoogleMapsService googleMapsService
    ) {
        this.googleMapsService = googleMapsService;
    }

    @GetMapping
    public RouteResponseDto getRoute(
            @RequestParam String origin,
            @RequestParam String destination,
            @RequestParam String mode
    ) throws Exception {

        return googleMapsService.getRoute(
                origin,
                destination,
                mode
        );
    }
}
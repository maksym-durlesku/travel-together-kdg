package kdg.be.com.integration4.webapi;

import kdg.be.com.integration4.domain.Route;
import kdg.be.com.integration4.service.GoogleMapsService;
import kdg.be.com.integration4.service.RouteService;
import kdg.be.com.integration4.webapi.dto.analytics.Co2ResultDto;
import kdg.be.com.integration4.webapi.dto.googlemaps.RouteResponseDto;
import kdg.be.com.integration4.webapi.dto.route.CreateRouteDto;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/routes")
public class RouteApiController {

    private final RouteService routeService;
    private final GoogleMapsService googleMapsService;

    public RouteApiController(RouteService routeService, GoogleMapsService googleMapsService) {
        this.routeService = routeService;
        this.googleMapsService = googleMapsService;
    }

    @GetMapping("/{id}/co2")
    public Co2ResultDto getCo2(@PathVariable Long id) {
        return routeService.getCo2ForRoute(id);
    }

    @GetMapping("/{id}")
    public Route getRouteById(@PathVariable Long id) {
        return routeService.getRouteById(id);
    }

    @PostMapping
    public Co2ResultDto createRoute(@RequestBody CreateRouteDto dto) {

        Route route = new Route();

        Route savedRoute = routeService.createRoute(
                route,
                dto.fromLat(),
                dto.fromLon(),
                dto.toLat(),
                dto.toLon(),
                dto.participants(),
                dto.transportType()
        );

        return new Co2ResultDto(
                savedRoute.getDistanceKm(),
                savedRoute.getBaselineEmissionKg(),
                savedRoute.getActualEmissionKg(),
                savedRoute.getSavedEmissionKg()
        );
    }
    @GetMapping
    public RouteResponseDto getGoogleRoute(
            @RequestParam String origin,
            @RequestParam String destination,
            @RequestParam String mode
    ) {
        return googleMapsService.getRoute(
                origin,
                destination,
                mode
        );
    }
}
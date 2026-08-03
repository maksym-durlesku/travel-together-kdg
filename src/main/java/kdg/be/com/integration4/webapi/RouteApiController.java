package kdg.be.com.integration4.webapi;

import kdg.be.com.integration4.domain.Route;
import kdg.be.com.integration4.service.GoogleMapsService;
import kdg.be.com.integration4.service.RouteService;
import kdg.be.com.integration4.webapi.dto.analytics.Co2ResultDto;
import kdg.be.com.integration4.webapi.dto.googlemaps.RouteResponseDto;
import kdg.be.com.integration4.webapi.dto.route.CreateRouteDto;
import kdg.be.com.integration4.webapi.dto.route.RouteDto;
import kdg.be.com.integration4.webapi.dto.route.RouteDtoMapper;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/routes")
public class RouteApiController {

    private final RouteService routeService;
    private final GoogleMapsService googleMapsService;
    private final RouteDtoMapper routeMapper;

    public RouteApiController(RouteService routeService, GoogleMapsService googleMapsService, RouteDtoMapper routeMapper) {
        this.routeService = routeService;
        this.googleMapsService = googleMapsService;
        this.routeMapper = routeMapper;
    }

    @GetMapping("/{id}/co2")
    public Co2ResultDto getCo2(@PathVariable Long id) {
        return routeService.getCo2ForRoute(id);
    }

    @GetMapping("/{id}")
    public RouteDto getRouteById(@PathVariable Long id) {
        return routeMapper.toDto(routeService.getRouteById(id));
    }

    @PostMapping
    public Co2ResultDto createRoute(@RequestBody CreateRouteDto dto) {

        Route savedRoute = routeService.createRoute(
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
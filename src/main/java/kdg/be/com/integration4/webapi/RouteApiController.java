package kdg.be.com.integration4.webapi;

import kdg.be.com.integration4.domain.Route;
import kdg.be.com.integration4.service.RouteService;
import kdg.be.com.integration4.webapi.dto.analytics.Co2ResultDto;
import kdg.be.com.integration4.webapi.dto.route.CreateRouteDto;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/routes")
public class RouteApiController {

    private final RouteService routeService;

    public RouteApiController(RouteService routeService) {
        this.routeService = routeService;
    }

    @GetMapping("/{id}/co2")
    public Co2ResultDto getCo2(@PathVariable Long id) {
        return routeService.getCo2ForRoute(id);
    }

    @GetMapping("/{id}")
    public Route getRoute(@PathVariable Long id) {
        return routeService.getRouteById(id);
    }

    @PostMapping
    public Co2ResultDto createRoute(@RequestBody CreateRouteDto dto) {

        Route route = new Route();

        Route saved = routeService.createRoute(
                route,
                dto.fromLat(),
                dto.fromLon(),
                dto.toLat(),
                dto.toLon(),
                dto.participants(),
                dto.transportType()
        );

        return new Co2ResultDto(
                saved.getDistanceKm(),
                saved.getBaselineEmissionKg(),
                saved.getActualEmissionKg(),
                saved.getSavedEmissionKg()
        );
    }
}
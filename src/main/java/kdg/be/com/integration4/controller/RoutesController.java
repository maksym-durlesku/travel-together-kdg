package kdg.be.com.integration4.controller;

import kdg.be.com.integration4.domain.Route;
import kdg.be.com.integration4.service.RouteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/routes")
public class RoutesController {

    private final RouteService routeService;

    public RoutesController(RouteService routeService) {
        this.routeService = routeService;
    }


    @GetMapping("/{id}")
    public String routeDetails(@PathVariable Long id,
                               Model model) {

        Route route = routeService.getRouteById(id);

        model.addAttribute("route", route);

        model.addAttribute(
                "fromLocation",
                route.getLocationList() != null &&
                        !route.getLocationList().isEmpty()
                        ? route.getLocationList().get(0)
                        : "Unknown"
        );

        model.addAttribute(
                "toLocation",
                route.getLocationList() != null &&
                        route.getLocationList().size() > 1
                        ? route.getLocationList().get(1)
                        : "Unknown"
        );

        return "routes/route-details";
    }
}
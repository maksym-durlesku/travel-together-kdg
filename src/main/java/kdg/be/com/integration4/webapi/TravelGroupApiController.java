package kdg.be.com.integration4.webapi;

import kdg.be.com.integration4.service.TravelGroupService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/travel-groups")
public class TravelGroupApiController {

    private final TravelGroupService travelGroupService;

    public TravelGroupApiController(TravelGroupService travelGroupService) {
        this.travelGroupService = travelGroupService;
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTravelGroup(@PathVariable Long id) {
        travelGroupService.deleteTravelGroup(id);
        return ResponseEntity.noContent().build();
    }
}
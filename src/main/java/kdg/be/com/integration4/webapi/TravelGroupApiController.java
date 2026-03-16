package kdg.be.com.integration4.webapi;

import jakarta.validation.Valid;
import kdg.be.com.integration4.domain.TravelGroup;
import kdg.be.com.integration4.service.TravelGroupService;
import kdg.be.com.integration4.webapi.dto.AddTravelGroupDto;
import kdg.be.com.integration4.webapi.dto.TravelGroupDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/travel-groups")
public class TravelGroupApiController {

    private final TravelGroupService travelGroupService;

    public TravelGroupApiController(TravelGroupService travelGroupService) {
        this.travelGroupService = travelGroupService;
    }

    @PostMapping
    public ResponseEntity<TravelGroupDto> createTravelGroup(@RequestBody @Valid AddTravelGroupDto dto) {
        TravelGroup createdTravelGroup = travelGroupService.createTravelGroup(
                dto.transportType(),
                dto.activityId()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(TravelGroupDto.fromTravelGroup(createdTravelGroup));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTravelGroup(@PathVariable Long id) {
        travelGroupService.deleteTravelGroup(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/join")
    public ResponseEntity<Void> joinTravelGroup(@PathVariable Long id) {
        travelGroupService.joinTravelGroup(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/leave")
    public ResponseEntity<Void> leaveTravelGroup(@PathVariable Long id) {
        travelGroupService.leaveTravelGroup(id);
        return ResponseEntity.noContent().build();
    }
}
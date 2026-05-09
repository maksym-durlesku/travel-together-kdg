package kdg.be.com.integration4.webapi;

import jakarta.validation.Valid;
import kdg.be.com.integration4.domain.TravelGroup;
import kdg.be.com.integration4.domain.enums.TransportType;
import kdg.be.com.integration4.service.TravelGroupService;
import kdg.be.com.integration4.webapi.dto.travelGroup.AddTravelGroupDto;
import kdg.be.com.integration4.webapi.dto.travelGroup.TravelGroupDto;
import kdg.be.com.integration4.webapi.dto.travelGroup.TravelGroupMembershipDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
                dto.activityId(),
                dto.fromLat(),
                dto.fromLon()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(TravelGroupDto.fromTravelGroup(createdTravelGroup));
    }
    @GetMapping("/transport-type")
    public ResponseEntity<List<TransportType>> getTransportTypes() {
        return ResponseEntity.ok(List.of(TransportType.values()));
    }

    @GetMapping
    public ResponseEntity<List<TravelGroupDto>> getTravelGroups(
            @RequestParam(required = false) TransportType transportType) {

        List<TravelGroup> groups = transportType != null
                ? travelGroupService.getTravelGroupsByTransportType(transportType)
                : travelGroupService.getAllTravelGroups();

        if (groups.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(groups.stream()
                .map(TravelGroupDto::fromTravelGroup)
                .toList());
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<TravelGroupDto> updateTravelGroup(@PathVariable Long id,
                                                            @RequestBody @Valid AddTravelGroupDto dto) {
        TravelGroup updatedTravelGroup = travelGroupService.updateTravelGroup(
                id,
                dto.transportType(),
                dto.activityId(),
                dto.fromLat(),
                dto.fromLon()
        );

        return ResponseEntity.ok(TravelGroupDto.fromTravelGroup(updatedTravelGroup));
    }

    @PatchMapping("/{id}/own")
    public ResponseEntity<TravelGroupDto> updateOwnTravelGroup(@PathVariable Long id,
                                                               @RequestBody @Valid AddTravelGroupDto dto) {
        TravelGroup updatedTravelGroup = travelGroupService.updateOwnTravelGroup(
                id,
                dto.transportType(),
                dto.activityId(),
                dto.fromLat(),
                dto.fromLon()
        );

        return ResponseEntity.ok(TravelGroupDto.fromTravelGroup(updatedTravelGroup));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTravelGroup(@PathVariable Long id) {
        travelGroupService.deleteTravelGroup(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/join")

    public ResponseEntity<TravelGroupMembershipDto> joinTravelGroup(@PathVariable Long id) {
        return ResponseEntity.ok(travelGroupService.joinTravelGroup(id));
    }

    @DeleteMapping("/{id}/leave")

    public ResponseEntity<TravelGroupMembershipDto> leaveTravelGroup(@PathVariable Long id) {
        return ResponseEntity.ok(travelGroupService.leaveTravelGroup(id));
    }
}
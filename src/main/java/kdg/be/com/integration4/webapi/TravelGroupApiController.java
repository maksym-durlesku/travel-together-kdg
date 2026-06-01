package kdg.be.com.integration4.webapi;

import jakarta.validation.Valid;
import kdg.be.com.integration4.domain.TravelGroup;
import kdg.be.com.integration4.domain.enums.TransportType;
import kdg.be.com.integration4.security.AuthenticatedUserService;
import kdg.be.com.integration4.service.TravelGroupService;
import kdg.be.com.integration4.webapi.dto.travelGroup.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/travel-groups")
public class TravelGroupApiController {

    private final TravelGroupService travelGroupService;
    private final AuthenticatedUserService authenticatedUserService;

    public TravelGroupApiController(TravelGroupService travelGroupService,
                                    AuthenticatedUserService authenticatedUserService) {

        this.travelGroupService = travelGroupService;
        this.authenticatedUserService = authenticatedUserService;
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

        return ResponseEntity.ok(
                groups.stream()
                        .map(TravelGroupDto::fromTravelGroup)
                        .toList()
        );
    }

    @GetMapping("/filter")
    public ResponseEntity<List<TravelGroupDto>> filterTravelGroups(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "ALL") String transportType,
            @RequestParam(defaultValue = "false") boolean mine,
            @RequestParam(defaultValue = "false") boolean joined
    ) {

        Long currentUserId = authenticatedUserService
                .getCurrentCustomUser()
                .getUserId();

        List<TravelGroupDto> groups = travelGroupService
                .getFilteredTravelGroups(
                        search,
                        transportType,
                        mine,
                        joined,
                        currentUserId
                )
                .stream()
                .map(TravelGroupDto::fromTravelGroup)
                .toList();

        return ResponseEntity.ok(groups);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<TravelGroupDetailsDto> updateTravelGroup(
            @PathVariable Long id,
            @RequestBody @Valid AddTravelGroupDto dto
    ) {

        TravelGroup updatedTravelGroup =
                travelGroupService.updateTravelGroup(
                        id,
                        dto.transportType(),
                        dto.activityId(),
                        dto.fromLat(),
                        dto.fromLon()
                );

        return ResponseEntity.ok(
                TravelGroupDetailsDto.fromTravelGroup(
                        updatedTravelGroup
                )
        );
    }

    @PatchMapping("/{id}/own")
    public ResponseEntity<TravelGroupDetailsDto> updateOwnTravelGroup(
            @PathVariable Long id,
            @RequestBody @Valid AddTravelGroupDto dto
    ) {

        TravelGroup updatedTravelGroup =
                travelGroupService.updateOwnTravelGroup(
                        id,
                        dto.transportType(),
                        dto.activityId(),
                        dto.fromLat(),
                        dto.fromLon()
                );

        return ResponseEntity.ok(
                TravelGroupDetailsDto.fromTravelGroup(
                        updatedTravelGroup
                )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTravelGroup(@PathVariable Long id) {

        travelGroupService.deleteTravelGroup(id);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/join")
    public ResponseEntity<TravelGroupMembershipDto> joinTravelGroup(@PathVariable Long id) {

        return ResponseEntity.ok(
                travelGroupService.joinTravelGroup(id)
        );
    }

    @DeleteMapping("/{id}/leave")
    public ResponseEntity<TravelGroupMembershipDto> leaveTravelGroup(@PathVariable Long id) {

        return ResponseEntity.ok(
                travelGroupService.leaveTravelGroup(id)
        );
    }

    @PostMapping("/{id}/location")
    public ResponseEntity<Void> shareLocation(@PathVariable Long id, @RequestBody ShareLocationDto dto) {

        travelGroupService.shareLocation(
                id,
                dto.latitude(),
                dto.longitude()
        );

        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/locations")
    public ResponseEntity<List<SharedLocationDto>> getLocations(@PathVariable Long id) {

        return ResponseEntity.ok(
                travelGroupService.getSharedLocations(id)
        );
    }
}
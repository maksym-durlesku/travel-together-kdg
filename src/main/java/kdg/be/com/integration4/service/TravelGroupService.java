package kdg.be.com.integration4.service;

import kdg.be.com.integration4.controller.exceptions.ResourceNotFoundException;
import kdg.be.com.integration4.controller.exceptions.ValidationException;
import kdg.be.com.integration4.domain.*;
import kdg.be.com.integration4.domain.enums.TransportType;
import kdg.be.com.integration4.domain.enums.UserRole;
import kdg.be.com.integration4.repository.*;
import kdg.be.com.integration4.security.AuthenticatedUserService;
import kdg.be.com.integration4.service.dto.TravelGroupDetailsDto;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TravelGroupService {

    private final TravelGroupRepository travelGroupRepository;
    private final TravelGroupMemberRepository travelGroupMemberRepository;
    private final AuthenticatedUserService authenticatedUserService;
    private final ActivityRepository activityRepository;
    private final TravelGroupMessageRepository travelGroupMessageRepository;
    private final RouteService routeService;
    private final RouteRepository routeRepository;

    public TravelGroupService(TravelGroupRepository travelGroupRepository,
                              TravelGroupMemberRepository travelGroupMemberRepository,
                              AuthenticatedUserService authenticatedUserService,
                              ActivityRepository activityRepository,
                              TravelGroupMessageRepository travelGroupMessageRepository,
                              RouteService routeService,
                              RouteRepository routeRepository) {
        this.travelGroupRepository = travelGroupRepository;
        this.travelGroupMemberRepository = travelGroupMemberRepository;
        this.authenticatedUserService = authenticatedUserService;
        this.activityRepository = activityRepository;
        this.travelGroupMessageRepository = travelGroupMessageRepository;
        this.routeService = routeService;
        this.routeRepository = routeRepository;
    }

    @Transactional(readOnly = true)
    public List<TravelGroup> getAllTravelGroups() {
        return travelGroupRepository.findAllWithActivity();
    }

    @Transactional(readOnly = true)
    public List<TravelGroup> getFilteredTravelGroups(String search,
                                                     String transportType,
                                                     boolean mine,
                                                     boolean joined,
                                                     Long currentUserId) {
        String cleanSearch = search == null ? "" : search.trim().toLowerCase();

        String transportFilter = transportType == null || transportType.isBlank()
                ? "ALL"
                : transportType.toUpperCase();

        return travelGroupRepository.findFilteredGroups(
                cleanSearch,
                transportFilter.equals("ALL")
                        ? null
                        : TransportType.valueOf(transportFilter),
                mine ? currentUserId : null,
                joined,
                currentUserId
        );
    }

    @Transactional
    public TravelGroup createTravelGroup(TransportType transportType,
                                         Long activityId,
                                         Double fromLat,
                                         Double fromLon) {

        User creator = authenticatedUserService.getCurrentUser();

        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new ResourceNotFoundException("Activity not found."));

        Route route = routeService.createRoute(
                fromLat,
                fromLon,
                activity.getLatitude(),
                activity.getLongitude(),
                1,
                transportType
        );

        TravelGroup travelGroup = new TravelGroup();
        travelGroup.setTransportType(transportType);
        travelGroup.setActivity(activity);
        travelGroup.setRoute(route);
        travelGroup.setCreator(creator);
        travelGroup.setCreatedAt(LocalDateTime.now());

        TravelGroup savedTravelGroup = travelGroupRepository.save(travelGroup);

        if (!travelGroupMemberRepository.isUserInGroup(
                creator.getId(),
                savedTravelGroup.getId()
        )) {

            TravelGroupMember creatorMember = new TravelGroupMember();
            creatorMember.setUser(creator);
            creatorMember.setTravelGroup(savedTravelGroup);
            creatorMember.setRoute(route);

            travelGroupMemberRepository.save(creatorMember);
        }

        return savedTravelGroup;
    }

    @Transactional
    @PreAuthorize("@authorizationService.canModifyTravelGroup(@authenticatedUserService.getCurrentUser(), #travelGroupId)")
    public TravelGroup updateTravelGroup(Long travelGroupId,
                                         TransportType transportType,
                                         Long activityId,
                                         Double fromLat,
                                         Double fromLon) {

        return updateTravelGroupFields(
                travelGroupId,
                transportType,
                activityId,
                fromLat,
                fromLon
        );
    }

    private TravelGroup updateTravelGroupFields(Long travelGroupId,
                                                TransportType transportType,
                                                Long activityId,
                                                Double fromLat,
                                                Double fromLon) {

        if (transportType == null) {
            throw new ValidationException("Transport type is required.");
        }

        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new ResourceNotFoundException("Activity not found."));

        TravelGroup travelGroup = travelGroupRepository.findByIdWithDetails(travelGroupId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Travel group not found."));

        Route savedRoute = routeService.createRoute(
                fromLat,
                fromLon,
                activity.getLatitude(),
                activity.getLongitude(),
                Math.max(
                        1,
                        travelGroupMemberRepository.countByTravelGroupId(travelGroupId)
                ),
                transportType
        );

        travelGroup.setTransportType(transportType);
        travelGroup.setActivity(activity);
        travelGroup.setRoute(savedRoute);

        return travelGroupRepository.save(travelGroup);
    }

    @Transactional
    @PreAuthorize("@authorizationService.canModifyTravelGroup(@authenticatedUserService.getCurrentUser(), #id)")
    public void deleteTravelGroup(Long id) {

        if (!travelGroupRepository.existsById(id)) {
            throw new ResourceNotFoundException("Travel group not found.");
        }

        TravelGroup travelGroup = travelGroupRepository.findByIdWithDetails(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Travel group not found."));

        Route route = travelGroup.getRoute();

        travelGroupMessageRepository.deleteAllByTravelGroup_Id(id);
        travelGroupMemberRepository.deleteAllByTravelGroup_Id(id);
        travelGroupRepository.delete(travelGroup);

        if (route != null) {
            routeRepository.delete(route);
        }
    }

    @Transactional(readOnly = true)
    public List<TravelGroup> getTravelGroupsByTransportType(TransportType transportType) {
        return travelGroupRepository.findByTransportType(transportType);
    }

    @Transactional(readOnly = true)
    public TravelGroupDetailsDto getTravelGroupDetails(Long travelGroupId, User currentUser) {

        TravelGroup group = travelGroupRepository.findByIdWithDetails(travelGroupId)
                .orElseThrow(() -> new ResourceNotFoundException("Travel group not found."));

        if (group.getRoute() != null) {
            group.getRoute().getLocationList().size();
            group.getRoute().getTransportTypeList().size();
            group.getRoute().getTimeList().size();
            group.getRoute().getTransitSteps().size();
        }

        List<TravelGroupMember> members = travelGroupMemberRepository.findAllByTravelGroupIdWithUser(travelGroupId);

        boolean canModify = currentUser.getUserRole() == UserRole.SUPER_ADMIN
                || currentUser.getUserRole() == UserRole.ADMIN
                || (group.getCreator() != null && group.getCreator().getId().equals(currentUser.getId()));

        boolean isMember = members.stream()
                .anyMatch(m -> m.getUser() != null && currentUser.getId().equals(m.getUser().getId()));

        List<Activity> activities = activityRepository.findAll();

        List<TravelGroupMessage> messages = isMember
                ? travelGroupMessageRepository.findByTravelGroupOrderBySentAt(group)
                : null;

        return new TravelGroupDetailsDto(group, members, canModify, isMember, activities, messages);
    }
}

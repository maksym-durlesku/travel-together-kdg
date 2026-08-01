package kdg.be.com.integration4.service;

import kdg.be.com.integration4.controller.exceptions.ResourceNotFoundException;
import kdg.be.com.integration4.controller.exceptions.UnauthorizedActionException;
import kdg.be.com.integration4.controller.exceptions.ValidationException;
import kdg.be.com.integration4.domain.*;
import kdg.be.com.integration4.domain.enums.NotificationType;
import kdg.be.com.integration4.domain.enums.TransportType;
import kdg.be.com.integration4.domain.enums.UserRole;
import kdg.be.com.integration4.repository.*;
import kdg.be.com.integration4.security.AuthenticatedUserService;
import kdg.be.com.integration4.service.dto.TravelGroupDetailsDto;
import kdg.be.com.integration4.webapi.dto.travelGroup.SharedLocationDto;
import kdg.be.com.integration4.webapi.dto.travelGroup.TravelGroupMembershipDto;
import kdg.be.com.integration4.webapi.dto.users.MemberDto;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class TravelGroupService {

    private final TravelGroupRepository travelGroupRepository;
    private final TravelGroupMemberRepository travelGroupMemberRepository;
    private final AuthenticatedUserService authenticatedUserService;
    private final ActivityRepository activityRepository;
    private final TravelGroupMessageRepository travelGroupMessageRepository;
    private final RouteService routeService;
    private final NotificationRepository notificationRepository;
    private final RouteRepository routeRepository;

    public TravelGroupService(TravelGroupRepository travelGroupRepository,
                              TravelGroupMemberRepository travelGroupMemberRepository,
                              AuthenticatedUserService authenticatedUserService,
                              ActivityRepository activityRepository,
                              TravelGroupMessageRepository travelGroupMessageRepository,
                              RouteService routeService,
                              NotificationRepository notificationRepository,
                              RouteRepository routeRepository) {
        this.travelGroupRepository = travelGroupRepository;
        this.travelGroupMemberRepository = travelGroupMemberRepository;
        this.authenticatedUserService = authenticatedUserService;
        this.activityRepository = activityRepository;
        this.travelGroupMessageRepository = travelGroupMessageRepository;
        this.routeService = routeService;
        this.notificationRepository = notificationRepository;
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

        return travelGroupRepository.findAllWithActivity()
                .stream()
                .filter(group -> matchesSearch(group, cleanSearch))
                .filter(group -> matchesTransportType(group, transportFilter))
                .filter(group -> matchesCreator(group, mine, currentUserId))
                .filter(group -> matchesJoined(group, joined, currentUserId))
                .sorted(Comparator.comparing(
                        group -> group.getActivity() != null && group.getActivity().getStartTime() != null
                                ? group.getActivity().getStartTime()
                                : LocalDateTime.MAX
                ))
                .toList();
    }

    private boolean matchesSearch(TravelGroup group, String search) {
        if (search == null || search.isBlank()) return true;

        Activity activity = group.getActivity();

        return containsIgnoreCase(group.getTransportType() != null ? group.getTransportType().name() : null, search)
                || containsIgnoreCase(activity != null ? activity.getTitle() : null, search)
                || containsIgnoreCase(activity != null ? activity.getDescription() : null, search)
                || containsIgnoreCase(activity != null ? activity.getLocationLabel() : null, search);
    }

    private boolean matchesTransportType(TravelGroup group, String transportFilter) {
        if (transportFilter == null || transportFilter.equals("ALL")) return true;

        return group.getTransportType() != null
                && group.getTransportType().name().equals(transportFilter);
    }

    private boolean matchesCreator(TravelGroup group, boolean mine, Long currentUserId) {
        if (!mine) return true;

        return group.getCreator() != null
                && group.getCreator().getId() != null
                && group.getCreator().getId().equals(currentUserId);
    }

    private boolean matchesJoined(TravelGroup group, boolean joined, Long currentUserId) {
        if (!joined) return true;

        if (group.getId() == null || currentUserId == null) return false;

        return travelGroupMemberRepository.isUserInGroup(currentUserId, group.getId());
    }

    private boolean containsIgnoreCase(String value, String search) {
        return value != null && value.toLowerCase().contains(search);
    }

    @Transactional(readOnly = true)
    public TravelGroup getTravelGroupById(Long id) {

        TravelGroup group = travelGroupRepository.findByIdWithDetails(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Travel group not found."));

        if (group.getRoute() != null) {
            group.getRoute().getLocationList().size();
            group.getRoute().getTransportTypeList().size();
            group.getRoute().getTimeList().size();
            group.getRoute().getTransitSteps().size();
        }

        return group;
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
                new Route(),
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

        Route route = travelGroup.getRoute();

        if (route == null) {
            route = new Route();
        }

        Route savedRoute = routeService.createRoute(
                route,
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

    @Transactional
    public TravelGroupMembershipDto joinTravelGroup(Long travelGroupId) {

        User currentUser = authenticatedUserService.getCurrentUser();

        TravelGroup travelGroup =
                travelGroupRepository.findByIdWithDetails(travelGroupId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException("Travel group not found."));

        if (!travelGroupMemberRepository.isUserInGroup(
                currentUser.getId(),
                travelGroupId
        )) {

            TravelGroupMember member = new TravelGroupMember();
            member.setUser(currentUser);
            member.setTravelGroup(travelGroup);
            member.setRoute(travelGroup.getRoute());

            travelGroupMemberRepository.save(member);

            notifyGroupMembers(
                    travelGroup,
                    currentUser,
                    getFullName(currentUser) + " joined " + getGroupName(travelGroup) + ".",
                    NotificationType.MESSAGE
            );
        }

        List<TravelGroupMember> members =
                getMembers(travelGroupId);

        routeService.recalculateRouteEmissions(
                travelGroup.getRoute(),
                members.size()
        );

        return new TravelGroupMembershipDto(
                true,
                members.size(),
                members.stream()
                        .map(member -> new MemberDto(
                                member.getUser().getId(),
                                getFullName(member.getUser())
                        ))
                        .toList()
        );
    }

    @Transactional
    public TravelGroupMembershipDto leaveTravelGroup(Long travelGroupId) {

        User currentUser = authenticatedUserService.getCurrentUser();

        TravelGroup travelGroup = travelGroupRepository.findByIdWithDetails(travelGroupId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Travel group not found."));

        if (travelGroupMemberRepository.isUserInGroup(
                currentUser.getId(),
                travelGroupId
        )) {

            travelGroupMemberRepository.deleteByUser_IdAndTravelGroup_Id(
                    currentUser.getId(),
                    travelGroupId
            );

            notifyGroupMembers(
                    travelGroup,
                    currentUser,
                    getFullName(currentUser) + " left " + getGroupName(travelGroup) + ".",
                    NotificationType.MESSAGE
            );
        }

        List<TravelGroupMember> members =
                getMembers(travelGroupId);

        routeService.recalculateRouteEmissions(
                travelGroup.getRoute(),
                members.size()
        );

        return new TravelGroupMembershipDto(
                false,
                members.size(),
                members.stream()
                        .map(member -> new MemberDto(
                                member.getUser().getId(),
                                getFullName(member.getUser())
                        ))
                        .toList()
        );
    }

    @Transactional(readOnly = true)
    public boolean isCurrentUserMember(Long travelGroupId) {

        User currentUser = authenticatedUserService.getCurrentUser();

        return travelGroupMemberRepository.isUserInGroup(
                currentUser.getId(),
                travelGroupId
        );
    }

    @Transactional(readOnly = true)
    public List<TravelGroupMember> getMembers(Long travelGroupId) {
        return travelGroupMemberRepository.findAllByTravelGroupIdWithUser(travelGroupId);
    }

    @Transactional(readOnly = true)
    public List<TravelGroup> getTravelGroupsByTransportType(TransportType transportType) {
        return travelGroupRepository.findByTransportType(transportType);
    }

    @Transactional(readOnly = true)
    public List<TravelGroup> getGroupsCreatedByUser(Long userId) {
        return travelGroupRepository.findAllByCreatorIdWithDetails(userId);
    }

    private void notifyGroupMembers(TravelGroup travelGroup,
                                    User actor,
                                    String content,
                                    NotificationType type) {

        String link = "/travel-groups/" + travelGroup.getId();

        travelGroupMemberRepository.findAllByTravelGroupIdWithUser(
                        travelGroup.getId()
                )
                .stream()
                .map(TravelGroupMember::getUser)
                .filter(user -> user != null && user.getId() != null)
                .filter(user ->
                        actor == null
                                || actor.getId() == null
                                || !user.getId().equals(actor.getId())
                )
                .forEach(user -> {

                    Notification notification = new Notification();
                    notification.setUser(user);
                    notification.setContent(content);
                    notification.setNotificationType(type);
                    notification.setLink(link);
                    notification.setReceivedAt(LocalDateTime.now());
                    notification.setRead(false);

                    notificationRepository.save(notification);
                });

        if (travelGroup.getCreator() != null
                && travelGroup.getCreator().getId() != null
                && actor != null
                && actor.getId() != null
                && !travelGroup.getCreator().getId().equals(actor.getId())
                && !travelGroupMemberRepository.isUserInGroup(
                travelGroup.getCreator().getId(),
                travelGroup.getId()
        )) {

            Notification notification = new Notification();
            notification.setUser(travelGroup.getCreator());
            notification.setContent(content);
            notification.setNotificationType(type);
            notification.setLink(link);
            notification.setReceivedAt(LocalDateTime.now());
            notification.setRead(false);

            notificationRepository.save(notification);
        }
    }

    private String getGroupName(TravelGroup travelGroup) {

        if (travelGroup.getActivity() != null
                && travelGroup.getActivity().getTitle() != null
                && !travelGroup.getActivity().getTitle().isBlank()) {

            return travelGroup.getActivity().getTitle();
        }

        return "travel group #" + travelGroup.getId();
    }

    private String getFullName(User user) {

        String firstName =
                user.getFirstName() == null ? "" : user.getFirstName();

        String lastName =
                user.getLastName() == null ? "" : user.getLastName();

        String fullName =
                (firstName + " " + lastName).trim();

        if (fullName.isBlank()) {
            return user.getEmail() == null
                    ? "Unknown user"
                    : user.getEmail();
        }

        return fullName;
    }

    @Transactional
    public void shareLocation(Long travelGroupId,
                              Double latitude,
                              Double longitude) {

        User currentUser = authenticatedUserService.getCurrentUser();

        if (!travelGroupMemberRepository.isUserInGroup(
                currentUser.getId(),
                travelGroupId
        )) {
            throw new UnauthorizedActionException(
                    "You are not a member of this travel group."
            );
        }

        TravelGroupMember member = travelGroupMemberRepository.findByUser_IdAndTravelGroup_Id(currentUser.getId(), travelGroupId)
                        .orElseThrow(() -> new ResourceNotFoundException("Membership not found."));

        member.setSharedLatitude(latitude);
        member.setSharedLongitude(longitude);
        member.setLocationSharedAt(LocalDateTime.now());

        travelGroupMemberRepository.save(member);
    }

    @Transactional(readOnly = true)
    public List<SharedLocationDto> getSharedLocations(Long travelGroupId) {

        User currentUser =
                authenticatedUserService.getCurrentUser();

        if (!travelGroupMemberRepository.isUserInGroup(
                currentUser.getId(),
                travelGroupId
        )) {
            throw new UnauthorizedActionException(
                    "You are not a member of this travel group."
            );
        }

        return travelGroupMemberRepository
                .findAllByTravelGroupIdWithUser(travelGroupId)
                .stream()
                .filter(m -> m.getSharedLatitude() != null)
                .map(m -> new SharedLocationDto(
                        m.getUser().getId(),
                        m.getUser().getFirstName() + " " +
                                m.getUser().getLastName(),
                        m.getSharedLatitude(),
                        m.getSharedLongitude(),
                        m.getLocationSharedAt()
                ))
                .toList();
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
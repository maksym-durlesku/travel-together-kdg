package kdg.be.com.integration4.service;

import kdg.be.com.integration4.domain.*;
import kdg.be.com.integration4.domain.enums.TransportType;
import kdg.be.com.integration4.domain.enums.UserRole;
import kdg.be.com.integration4.repository.*;
import kdg.be.com.integration4.security.AuthenticatedUserService;
import kdg.be.com.integration4.webapi.dto.users.MemberDto;
import kdg.be.com.integration4.webapi.dto.travelGroup.TravelGroupMembershipDto;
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
    private final UserRepository userRepository;
    private final TravelGroupMessageRepository travelGroupMessageRepository;
    private final RouteService routeService;

    public TravelGroupService(TravelGroupRepository travelGroupRepository,
                              TravelGroupMemberRepository travelGroupMemberRepository,
                              AuthenticatedUserService authenticatedUserService,
                              ActivityRepository activityRepository,
                              UserRepository userRepository,
                              TravelGroupMessageRepository travelGroupMessageRepository,
                              RouteService routeService) {

        this.travelGroupRepository = travelGroupRepository;
        this.travelGroupMemberRepository = travelGroupMemberRepository;
        this.authenticatedUserService = authenticatedUserService;
        this.activityRepository = activityRepository;
        this.userRepository = userRepository;
        this.travelGroupMessageRepository = travelGroupMessageRepository;
        this.routeService = routeService;
    }

    @Transactional(readOnly = true)
    public List<TravelGroup> getAllTravelGroups() {
        return travelGroupRepository.findAllWithActivity();
    }

    @Transactional(readOnly = true)
    public TravelGroup getTravelGroupById(Long id) {
        return travelGroupRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new IllegalArgumentException("Travel group not found."));
    }

    @Transactional
    public TravelGroup createTravelGroup(
            TransportType transportType,
            Long activityId,
            Double fromLat,
            Double fromLon
    ) {
        User creator = authenticatedUserService.getCurrentUser();

        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new IllegalArgumentException("Activity not found."));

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

        return travelGroupRepository.save(travelGroup);
    }

    @Transactional
    @PreAuthorize("@travelGroupService.canModify(@authenticatedUserService.getCurrentCustomUser().userId, #id)")
    public void deleteTravelGroup(Long id) {
        if (!travelGroupRepository.existsById(id)) {
            throw new IllegalArgumentException("Travel group not found.");
        }

        travelGroupMessageRepository.deleteAllByTravelGroup_Id(id);
        travelGroupMemberRepository.deleteAllByTravelGroup_Id(id);
        travelGroupRepository.deleteById(id);
    }

    @Transactional
    public TravelGroupMembershipDto joinTravelGroup(Long travelGroupId) {
        User currentUser = authenticatedUserService.getCurrentUser();

        TravelGroup travelGroup = travelGroupRepository.findByIdWithDetails(travelGroupId)
                .orElseThrow(() -> new IllegalArgumentException("Travel group not found."));

        boolean alreadyMember = travelGroupMemberRepository
                .isUserInGroup(currentUser.getId(), travelGroupId);

        if (!alreadyMember) {
            TravelGroupMember member = new TravelGroupMember();
            member.setUser(currentUser);
            member.setTravelGroup(travelGroup);
            member.setRoute(travelGroup.getRoute());
            travelGroupMemberRepository.save(member);
        }

        List<TravelGroupMember> members = getMembers(travelGroupId);

        return new TravelGroupMembershipDto(
                true,
                members.size(),
                members.stream()
                        .map(m -> new MemberDto(
                                m.getUser().getId(),
                                m.getUser().getFirstName() + " " + m.getUser().getLastName()
                        ))
                        .toList()
        );
    }

    @Transactional
    public TravelGroupMembershipDto leaveTravelGroup(Long travelGroupId) {
        User currentUser = authenticatedUserService.getCurrentUser();

        if (travelGroupMemberRepository
                .isUserInGroup(currentUser.getId(), travelGroupId)) {
            travelGroupMemberRepository
                    .deleteByUser_IdAndTravelGroup_Id(currentUser.getId(), travelGroupId);
        }

        List<TravelGroupMember> members = getMembers(travelGroupId);

        return new TravelGroupMembershipDto(
                false,
                members.size(),
                members.stream()
                        .map(m -> new MemberDto(
                                m.getUser().getId(),
                                m.getUser().getFirstName() + " " + m.getUser().getLastName()
                        ))
                        .toList()
        );
    }

    @Transactional(readOnly = true)
    public boolean isCurrentUserMember(Long travelGroupId) {
        User currentUser = authenticatedUserService.getCurrentUser();

        return travelGroupMemberRepository
                .isUserInGroup(currentUser.getId(), travelGroupId);
    }

    @Transactional(readOnly = true)
    public List<TravelGroupMember> getMembers(Long travelGroupId) {
        return travelGroupMemberRepository.findAllByTravelGroupIdWithUser(travelGroupId);
    }

    public List<TravelGroup> getTravelGroupsByTransportType(TransportType transportType) {
        return travelGroupRepository.findByTransportType(transportType);
    }

    public boolean canModify(Long userId, Long travelGroupId) {
        User applicationUser = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        if (applicationUser.getUserRole() == UserRole.SUPER_ADMIN ||
                applicationUser.getUserRole() == UserRole.ADMIN
//                || applicationUser.getUserRole() == UserRole.MODERATOR
        ) {
            return true;
        }

        TravelGroup travelGroup = travelGroupRepository.findByIdWithDetails(travelGroupId)
                .orElseThrow(() -> new IllegalArgumentException("Travel group not found."));

        return travelGroup.getCreator() != null
                && travelGroup.getCreator().getId().equals(userId);
    }

    @Transactional(readOnly = true)
    public List<TravelGroup> getGroupsCreatedByUser(Long userId) {
        return travelGroupRepository.findAllByCreatorIdWithDetails(userId);
    }
}
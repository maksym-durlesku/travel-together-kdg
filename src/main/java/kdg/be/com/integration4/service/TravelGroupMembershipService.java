package kdg.be.com.integration4.service;

import kdg.be.com.integration4.controller.exceptions.ResourceNotFoundException;
import kdg.be.com.integration4.domain.TravelGroup;
import kdg.be.com.integration4.domain.TravelGroupMember;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.repository.TravelGroupMemberRepository;
import kdg.be.com.integration4.repository.TravelGroupRepository;
import kdg.be.com.integration4.security.AuthenticatedUserService;
import kdg.be.com.integration4.util.UserUtils;
import kdg.be.com.integration4.webapi.dto.travelGroup.TravelGroupMembershipDto;
import kdg.be.com.integration4.webapi.dto.users.MemberDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TravelGroupMembershipService {

    private final TravelGroupRepository travelGroupRepository;
    private final TravelGroupMemberRepository memberRepository;
    private final AuthenticatedUserService authenticatedUserService;
    private final RouteService routeService;
    private final TravelGroupNotificationService notificationService;

    public TravelGroupMembershipService(TravelGroupRepository travelGroupRepository,
                                        TravelGroupMemberRepository memberRepository,
                                        AuthenticatedUserService authenticatedUserService,
                                        RouteService routeService,
                                        TravelGroupNotificationService notificationService) {
        this.travelGroupRepository = travelGroupRepository;
        this.memberRepository = memberRepository;
        this.authenticatedUserService = authenticatedUserService;
        this.routeService = routeService;
        this.notificationService = notificationService;
    }

    @Transactional
    public TravelGroupMembershipDto joinTravelGroup(Long travelGroupId) {
        User currentUser = authenticatedUserService.getCurrentUser();
        TravelGroup travelGroup = getTravelGroup(travelGroupId);

        if (!memberRepository.isUserInGroup(currentUser.getId(), travelGroupId)) {
            TravelGroupMember member = new TravelGroupMember();
            member.setUser(currentUser);
            member.setTravelGroup(travelGroup);
            member.setRoute(travelGroup.getRoute());
            memberRepository.save(member);

            notificationService.notifyGroupMembers(
                    travelGroup,
                    currentUser,
                    UserUtils.getFullName(currentUser) + " joined " + getGroupName(travelGroup) + "."
            );
        }

        return buildMembershipDto(travelGroup, true);
    }

    @Transactional
    public TravelGroupMembershipDto leaveTravelGroup(Long travelGroupId) {
        User currentUser = authenticatedUserService.getCurrentUser();
        TravelGroup travelGroup = getTravelGroup(travelGroupId);

        if (memberRepository.isUserInGroup(currentUser.getId(), travelGroupId)) {
            memberRepository.deleteByUser_IdAndTravelGroup_Id(currentUser.getId(), travelGroupId);

            notificationService.notifyGroupMembers(
                    travelGroup,
                    currentUser,
                    UserUtils.getFullName(currentUser) + " left " + getGroupName(travelGroup) + "."
            );
        }

        return buildMembershipDto(travelGroup, false);
    }

    @Transactional(readOnly = true)
    public boolean isCurrentUserMember(Long travelGroupId) {
        User currentUser = authenticatedUserService.getCurrentUser();
        return memberRepository.isUserInGroup(currentUser.getId(), travelGroupId);
    }

    @Transactional(readOnly = true)
    public List<TravelGroupMember> getMembers(Long travelGroupId) {
        return memberRepository.findAllByTravelGroupIdWithUser(travelGroupId);
    }

    private TravelGroup getTravelGroup(Long travelGroupId) {
        return travelGroupRepository.findByIdWithDetails(travelGroupId)
                .orElseThrow(() -> new ResourceNotFoundException("Travel group not found."));
    }

    private TravelGroupMembershipDto buildMembershipDto(TravelGroup travelGroup, boolean joined) {
        List<TravelGroupMember> members = memberRepository.findAllByTravelGroupIdWithUser(travelGroup.getId());
        routeService.recalculateRouteEmissions(travelGroup.getRoute(), members.size());

        return new TravelGroupMembershipDto(
                joined,
                members.size(),
                members.stream()
                        .map(member -> new MemberDto(
                                member.getUser().getId(),
                                UserUtils.getFullName(member.getUser())
                        ))
                        .toList()
        );
    }

    private String getGroupName(TravelGroup travelGroup) {
        if (travelGroup.getActivity() != null
                && travelGroup.getActivity().getTitle() != null
                && !travelGroup.getActivity().getTitle().isBlank()) {
            return travelGroup.getActivity().getTitle();
        }
        return "travel group #" + travelGroup.getId();
    }
}

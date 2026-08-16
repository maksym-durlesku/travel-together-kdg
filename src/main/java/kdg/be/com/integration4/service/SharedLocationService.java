package kdg.be.com.integration4.service;

import kdg.be.com.integration4.controller.exceptions.ResourceNotFoundException;
import kdg.be.com.integration4.controller.exceptions.UnauthorizedActionException;
import kdg.be.com.integration4.domain.TravelGroupMember;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.repository.TravelGroupMemberRepository;
import kdg.be.com.integration4.security.AuthenticatedUserService;
import kdg.be.com.integration4.webapi.dto.travelGroup.SharedLocationResponseDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SharedLocationService {

    private final TravelGroupMemberRepository memberRepository;
    private final AuthenticatedUserService authenticatedUserService;

    public SharedLocationService(TravelGroupMemberRepository memberRepository,
                                 AuthenticatedUserService authenticatedUserService) {
        this.memberRepository = memberRepository;
        this.authenticatedUserService = authenticatedUserService;
    }

    @Transactional
    public void shareLocation(Long travelGroupId, Double latitude, Double longitude) {
        User currentUser = authenticatedUserService.getCurrentUser();
        requireMembership(currentUser.getId(), travelGroupId);

        TravelGroupMember member = memberRepository
                .findByUser_IdAndTravelGroup_Id(currentUser.getId(), travelGroupId)
                .orElseThrow(() -> new ResourceNotFoundException("Membership not found."));

        member.setSharedLatitude(latitude);
        member.setSharedLongitude(longitude);
        member.setLocationSharedAt(LocalDateTime.now());
    }

    @Transactional(readOnly = true)
    public List<SharedLocationResponseDto> getSharedLocations(Long travelGroupId) {
        User currentUser = authenticatedUserService.getCurrentUser();
        requireMembership(currentUser.getId(), travelGroupId);

        return memberRepository.findAllByTravelGroupIdWithUser(travelGroupId)
                .stream()
                .filter(member -> member.getSharedLatitude() != null)
                .map(member -> new SharedLocationResponseDto(
                        member.getUser().getId(),
                        member.getUser().getFirstName() + " " + member.getUser().getLastName(),
                        member.getSharedLatitude(),
                        member.getSharedLongitude(),
                        member.getLocationSharedAt()
                ))
                .toList();
    }

    private void requireMembership(Long userId, Long travelGroupId) {
        if (!memberRepository.isUserInGroup(userId, travelGroupId)) {
            throw new UnauthorizedActionException("You are not a member of this travel group.");
        }
    }
}

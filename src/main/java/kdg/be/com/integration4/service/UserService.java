package kdg.be.com.integration4.service;

import kdg.be.com.integration4.domain.TravelGroupMember;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.domain.enums.UserRole;
import kdg.be.com.integration4.repository.TravelGroupMemberRepository;
import kdg.be.com.integration4.repository.UserRepository;
import kdg.be.com.integration4.security.AuthenticatedUserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final AuthenticatedUserService authenticatedUserService;
    private final TravelGroupMemberRepository travelGroupMemberRepository;

    public UserService(UserRepository userRepository,
                       AuthenticatedUserService authenticatedUserService,
                       TravelGroupMemberRepository travelGroupMemberRepository) {
        this.userRepository = userRepository;
        this.authenticatedUserService = authenticatedUserService;
        this.travelGroupMemberRepository = travelGroupMemberRepository;
    }

    public List<User> getAllUsers() {
        return userRepository.findAllByOrderByIdAsc();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    public User getCurrentUser() {
        return authenticatedUserService.getCurrentUser();
    }

    public List<TravelGroupMember> getCurrentUserTravelGroups() {
        User currentUser = authenticatedUserService.getCurrentUser();
        return travelGroupMemberRepository.findAllByUserIdWithTravelGroup(currentUser.getId());
    }

    public boolean canManageRoles(Long userId) {
        User applicationUser = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        return applicationUser.getUserRole() == UserRole.SUPER_ADMIN;
    }

    @PreAuthorize("@userService.canManageRoles(@authenticatedUserService.getCurrentCustomUser().userId)")
    public User changeUserRole(Long targetUserId, UserRole newRole) {
        Long currentUserId = authenticatedUserService.getCurrentCustomUser().getUserId();

        if (currentUserId.equals(targetUserId)) {
            throw new IllegalArgumentException("You cannot change your own role.");
        }

        User targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new IllegalArgumentException("Target user not found."));

        targetUser.setUserRole(newRole);
        return userRepository.save(targetUser);
    }
}
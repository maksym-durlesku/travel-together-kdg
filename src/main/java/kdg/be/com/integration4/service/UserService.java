package kdg.be.com.integration4.service;

import kdg.be.com.integration4.domain.Activity;
import kdg.be.com.integration4.domain.TravelGroupMember;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.domain.enums.UserRole;
import kdg.be.com.integration4.repository.ActivityRepository;
import kdg.be.com.integration4.repository.TravelGroupMemberRepository;
import kdg.be.com.integration4.repository.TravelGroupRepository;
import kdg.be.com.integration4.repository.UserRepository;
import kdg.be.com.integration4.security.AuthenticatedUserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final AuthenticatedUserService authenticatedUserService;
    private final TravelGroupMemberRepository travelGroupMemberRepository;
    private final ActivityRepository activityRepository;
    private final TravelGroupRepository travelGroupRepository;

    public UserService(UserRepository userRepository,
                       AuthenticatedUserService authenticatedUserService,
                       TravelGroupMemberRepository travelGroupMemberRepository,
                       ActivityRepository activityRepository,
                       TravelGroupRepository travelGroupRepository) {
        this.userRepository = userRepository;
        this.authenticatedUserService = authenticatedUserService;
        this.travelGroupMemberRepository = travelGroupMemberRepository;
        this.activityRepository = activityRepository;
        this.travelGroupRepository = travelGroupRepository;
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

    @Transactional
    @PreAuthorize("@userService.canManageRoles(@authenticatedUserService.getCurrentCustomUser().userId)")
    public void deleteUser(Long id) {

        Long currentUserId = authenticatedUserService.getCurrentCustomUser().getUserId();

        if (currentUserId.equals(id)) {
            throw new IllegalArgumentException("You cannot delete yourself.");
        }

        travelGroupMemberRepository.deleteAllByUser_Id(id);
        activityRepository.deleteAllByCreator_Id(id);
        travelGroupRepository.deleteAllByCreator_Id(id);
        userRepository.deleteById(id);
    }

    public List<Activity> getUserActivities(Long userId) {
        return activityRepository.findAllByCreatorId(userId);
    }

    public List<TravelGroupMember> getUserTravelGroups(Long userId) {
        return travelGroupMemberRepository.findAllByUserIdWithTravelGroup(userId);
    }

    @Transactional(readOnly = true)
    public List<User> searchUsers(String query) {
        if (query == null || query.isBlank()) {
            return userRepository.findAllByOrderByIdAsc();
        }
        return userRepository.searchByName(query);
    }
}
package kdg.be.com.integration4.security;

import kdg.be.com.integration4.controller.exceptions.ResourceNotFoundException;
import kdg.be.com.integration4.domain.Activity;
import kdg.be.com.integration4.domain.TravelGroup;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.domain.enums.UserRole;
import kdg.be.com.integration4.repository.ActivityRepository;
import kdg.be.com.integration4.repository.TravelGroupRepository;
import kdg.be.com.integration4.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class AuthorizationService {
    private final UserRepository userRepository;
    private final TravelGroupRepository travelGroupRepository;
    private final AuthenticatedUserService authenticatedUserService;
    private final ActivityRepository activityRepository;

    public AuthorizationService(UserRepository userRepository, TravelGroupRepository travelGroupRepository, AuthenticatedUserService authenticatedUserService, ActivityRepository activityRepository){
        this.userRepository = userRepository;
        this.travelGroupRepository = travelGroupRepository;
        this.authenticatedUserService = authenticatedUserService;
        this.activityRepository = activityRepository;
    }

    public boolean canManageRoles(Long userId) {
        User applicationUser = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        return applicationUser.getUserRole() == UserRole.SUPER_ADMIN;
    }

    public boolean canViewAnalytics(Long userId) {
        User applicationUser = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        return applicationUser.getUserRole() == UserRole.SUPER_ADMIN || applicationUser.getUserRole() == UserRole.ADMIN;
    }

    public boolean canAccessAdminPanel(Long userId) {
        User applicationUser = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        return applicationUser.getUserRole() == UserRole.SUPER_ADMIN
                || applicationUser.getUserRole() == UserRole.ADMIN
                || applicationUser.getUserRole() == UserRole.MODERATOR;
    }

    public boolean canModifyTravelGroup(Long userId, Long travelGroupId) {

        User applicationUser = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        if (applicationUser.getUserRole() == UserRole.SUPER_ADMIN ||
                applicationUser.getUserRole() == UserRole.ADMIN) {
            return true;
        }

        TravelGroup travelGroup = travelGroupRepository.findByIdWithDetails(travelGroupId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Travel group not found."));

        return travelGroup.getCreator() != null
                && travelGroup.getCreator().getId().equals(userId);
    }

    public boolean canDeleteActivity(Long activityId) {
        User user = authenticatedUserService.getCurrentUser();

        if (user.getUserRole() == UserRole.ADMIN ||
                user.getUserRole() == UserRole.SUPER_ADMIN ||
                user.getUserRole() == UserRole.MODERATOR) {
            return true;
        }

        Activity activity = activityRepository.findByIdWithCreator(activityId)
                .orElseThrow(() -> new ResourceNotFoundException("Activity not found."));

        return activity.getCreator() != null &&
                activity.getCreator().getId().equals(user.getId());
    }

    public boolean canUpdateActivity(Long userId, Long activityId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        if (user.getUserRole() == UserRole.SUPER_ADMIN ||
                user.getUserRole() == UserRole.ADMIN) {
            return true;
        }

        Activity activity = activityRepository.findByIdWithCreator(activityId)
                .orElseThrow(() -> new ResourceNotFoundException("Activity not found."));

        return activity.getCreator() != null &&
                activity.getCreator().getId().equals(userId);
    }
}

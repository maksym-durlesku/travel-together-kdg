package kdg.be.com.integration4.service;

import kdg.be.com.integration4.controller.exceptions.ResourceNotFoundException;
import kdg.be.com.integration4.controller.exceptions.ValidationException;
import kdg.be.com.integration4.domain.Activity;
import kdg.be.com.integration4.domain.TravelGroup;
import kdg.be.com.integration4.domain.TravelGroupMember;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.domain.enums.UserRole;
import kdg.be.com.integration4.repository.*;
import kdg.be.com.integration4.security.AuthenticatedUserService;
import kdg.be.com.integration4.service.dto.ProfilePageDto;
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
    private final TravelGroupMessageRepository travelGroupMessageRepository;
    private final NotificationRepository notificationRepository;
    private final UserRelationshipRepository userRelationshipRepository;
    private final ReportRepository reportRepository;


    public UserService(UserRepository userRepository,
                       AuthenticatedUserService authenticatedUserService,
                       TravelGroupMemberRepository travelGroupMemberRepository,
                       ActivityRepository activityRepository,
                       TravelGroupRepository travelGroupRepository,
                       TravelGroupMessageRepository travelGroupMessageRepository,
                       NotificationRepository notificationRepository,
                       UserRelationshipRepository userRelationshipRepository,
                       ReportRepository reportRepository) {
        this.userRepository = userRepository;
        this.authenticatedUserService = authenticatedUserService;
        this.travelGroupMemberRepository = travelGroupMemberRepository;
        this.activityRepository = activityRepository;
        this.travelGroupRepository = travelGroupRepository;
        this.travelGroupMessageRepository = travelGroupMessageRepository;
        this.notificationRepository = notificationRepository;
        this.userRelationshipRepository = userRelationshipRepository;
        this.reportRepository = reportRepository;
    }

    public List<User> getAllUsers() {
        return userRepository.findAllByOrderByIdAsc();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public User getCurrentUser() {
        return authenticatedUserService.getCurrentUser();
    }

    public List<TravelGroupMember> getCurrentUserTravelGroups() {
        User currentUser = authenticatedUserService.getCurrentUser();
        return travelGroupMemberRepository.findAllByUserIdWithTravelGroup(currentUser.getId());
    }

    @PreAuthorize("@authorizationService.canManageRoles(@authenticatedUserService.getCurrentUser())")
    public User changeUserRole(Long targetUserId, UserRole newRole) {
        Long currentUserId = authenticatedUserService.getCurrentCustomUser().getUserId();

        if (currentUserId.equals(targetUserId)) {
            throw new ValidationException("You cannot change your own role.");
        }

        User targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Target user not found."));

        targetUser.setUserRole(newRole);
        return userRepository.save(targetUser);
    }

    @Transactional
    @PreAuthorize("@authorizationService.canManageRoles(@authenticatedUserService.getCurrentUser())")
    public void deleteUser(Long id) {
        Long currentUserId = authenticatedUserService.getCurrentCustomUser().getUserId();
        if (currentUserId.equals(id)) {
            throw new ValidationException("You cannot delete yourself.");
        }
        User user = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found."));
        travelGroupMessageRepository.deleteAllBySender_Id(id);
        reportRepository.deleteAllByReportedBy_Id(id);
        reportRepository.deleteAllByReportedUser_Id(id);
        notificationRepository.deleteAllNotificationsByUserId(id);
        userRelationshipRepository.deleteAllBySender_Id(id);
        userRelationshipRepository.deleteAllByReceiver_Id(id);
        travelGroupMemberRepository.deleteAllByUser_Id(id);
        List<TravelGroup> createdGroups = travelGroupRepository.findAllByCreator_Id(id);
        for (TravelGroup group : createdGroups) {
            group.setCreator(null);
        }
        List<Activity> createdActivities = activityRepository.findAllByCreatorId(id);
        for (Activity activity : createdActivities) {
            activity.setCreator(null);
        }
        userRepository.delete(user);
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

    @Transactional(readOnly = true)
    public ProfilePageDto getOwnProfileData(Long userId) {

        User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found."));
        List<TravelGroupMember> memberships = travelGroupMemberRepository.findAllByUserIdWithTravelGroup(userId);
        boolean hasMemberships = !memberships.isEmpty();
        List<TravelGroup> createdGroups = travelGroupRepository.findAllByCreatorIdWithDetails(userId);
        List<Activity> createdActivities = activityRepository.findAllByCreatorId(userId);
        return new ProfilePageDto(user, memberships, hasMemberships, createdGroups, createdActivities);
    }
}
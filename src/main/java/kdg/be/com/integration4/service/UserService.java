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
import reactor.core.publisher.Sinks;

import java.util.List;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final AuthenticatedUserService authenticatedUserService;
    private final TravelGroupMemberRepository travelGroupMemberRepository;
    private final ActivityRepository activityRepository;
    private final TravelGroupRepository travelGroupRepository;
    private final NotificationRepository notificationRepository;
    private final ReportRepository reportRepository;
    private final MessageRepository messageRepository;
    private final ChatRepository chatRepository;
    private final TravelGroupMessageRepository travelGroupMessageRepository;
    private final FriendRepository friendRepository;


    public UserService(UserRepository userRepository,
                       AuthenticatedUserService authenticatedUserService,
                       TravelGroupMemberRepository travelGroupMemberRepository,
                       ActivityRepository activityRepository,
                       TravelGroupRepository travelGroupRepository,
                       NotificationRepository notificationRepository, ReportRepository reportRepository,
                       MessageRepository messageRepository, ChatRepository chatRepository,
                       TravelGroupMessageRepository travelGroupMessageRepository, FriendRepository friendRepository) {
        this.userRepository = userRepository;
        this.authenticatedUserService = authenticatedUserService;
        this.travelGroupMemberRepository = travelGroupMemberRepository;
        this.activityRepository = activityRepository;
        this.travelGroupRepository = travelGroupRepository;
        this.notificationRepository = notificationRepository;
        this.reportRepository = reportRepository;
        this.messageRepository = messageRepository;
        this.chatRepository = chatRepository;
        this.travelGroupMessageRepository = travelGroupMessageRepository;
        this.friendRepository = friendRepository;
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

    @PreAuthorize("@authorizationService.canManageRoles(@authenticatedUserService.getCurrentUser())")
    public void changeUserRole(Long targetUserId, UserRole newRole) {
        Long currentUserId = authenticatedUserService.getCurrentCustomUser().getUserId();

        if (currentUserId.equals(targetUserId)) {
            throw new ValidationException("You cannot change your own role.");
        }

        User targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Target user not found."));

        targetUser.setUserRole(newRole);
        userRepository.save(targetUser);
    }

    @Transactional
    @PreAuthorize("@authorizationService.canManageRoles(@authenticatedUserService.getCurrentUser())")
    public void deleteUser(Long id) {
        Long currentUserId = authenticatedUserService.getCurrentCustomUser().getUserId();
        if (currentUserId.equals(id)) {
            throw new ValidationException("You cannot delete yourself.");
        }
        User user = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found."));
        messageRepository.deleteAllFromChatsByUserId(id);
        chatRepository.deleteAllByParticipantId(id);
        travelGroupMessageRepository.deleteAllBySender_Id(id);
        reportRepository.deleteAllByReportedBy_Id(id);
        reportRepository.deleteAllByReportedUser_Id(id);
        notificationRepository.deleteAllNotificationsByUserId(id);
        friendRepository.deleteAllBySender_Id(id);
        friendRepository.deleteAllByReceiver_Id(id);
        travelGroupMemberRepository.deleteAllByUser_Id(id);
        travelGroupRepository.clearCreatorByUserId(id);
        activityRepository.clearCreatorByUserId(id);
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

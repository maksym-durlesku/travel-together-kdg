package kdg.be.com.integration4.service;

import kdg.be.com.integration4.controller.exceptions.ResourceNotFoundException;
import kdg.be.com.integration4.controller.exceptions.UnauthorizedActionException;
import kdg.be.com.integration4.controller.exceptions.ValidationException;
import kdg.be.com.integration4.domain.TravelGroup;
import kdg.be.com.integration4.domain.TravelGroupMessage;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.domain.enums.NotificationType;
import kdg.be.com.integration4.repository.TravelGroupMemberRepository;
import kdg.be.com.integration4.repository.TravelGroupMessageRepository;
import kdg.be.com.integration4.repository.TravelGroupRepository;
import kdg.be.com.integration4.security.AuthenticatedUserService;
import kdg.be.com.integration4.util.ActiveChatTracker;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TravelGroupMessageService {

    private final TravelGroupMessageRepository messageRepository;
    private final TravelGroupRepository travelGroupRepository;
    private final TravelGroupMemberRepository memberRepository;
    private final AuthenticatedUserService authenticatedUserService;
    private final NotificationService notificationService;
    private final ActiveChatTracker activeChatTracker;

    public TravelGroupMessageService(TravelGroupMessageRepository messageRepository,
                                     TravelGroupRepository travelGroupRepository,
                                     AuthenticatedUserService authenticatedUserService,
                                     TravelGroupMemberRepository memberRepository,
                                     NotificationService notificationService,
                                     ActiveChatTracker activeChatTracker) {
        this.messageRepository = messageRepository;
        this.travelGroupRepository = travelGroupRepository;
        this.authenticatedUserService = authenticatedUserService;
        this.memberRepository = memberRepository;
        this.notificationService = notificationService;
        this.activeChatTracker = activeChatTracker;
    }

    @Transactional(readOnly = true)
    public List<TravelGroupMessage> getMessages(Long groupId) {
        TravelGroup group = travelGroupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found."));

        User currentUser = authenticatedUserService.getCurrentUser();

        boolean isMember = memberRepository.isUserInGroup(
                currentUser.getId(), groupId
        );

        if (!isMember) {
            throw new UnauthorizedActionException("Access denied.");
        }

        return messageRepository.findByTravelGroupOrderBySentAt(group);
    }

    @Transactional
    public TravelGroupMessage sendMessageAndReturn(Long groupId, String content) {
        User currentUser = authenticatedUserService.getCurrentUser();

        boolean isMember = memberRepository.isUserInGroup(
                currentUser.getId(), groupId
        );

        if (!isMember) {
            throw new UnauthorizedActionException("Access denied.");
        }

        TravelGroup group = travelGroupRepository.findByIdWithDetails(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found."));

        if (content == null || content.isBlank()) {
            throw new ValidationException("Message cannot be empty.");
        }

        TravelGroupMessage message = new TravelGroupMessage();
        message.setTravelGroup(group);
        message.setSender(currentUser);
        message.setContent(content.trim());
        message.setSentAt(LocalDateTime.now());

        TravelGroupMessage savedMessage = messageRepository.save(message);

        notifyOtherGroupMembersAboutMessage(group, currentUser);

        return savedMessage;
    }

    private void notifyOtherGroupMembersAboutMessage(TravelGroup group, User sender) {
        String senderName = getFullName(sender);
        String groupName = getGroupName(group);
        String link = "/travel-groups/" + group.getId() + "/chat";

        memberRepository.findAllByTravelGroupIdWithUser(group.getId())
                .stream()
                .map(member -> member.getUser())
                .filter(user -> user != null && user.getId() != null)
                .filter(user -> !user.getId().equals(sender.getId()))
                .filter(user -> !activeChatTracker.isViewingGroupChat(user.getId(), group.getId())) // ← add this
                .forEach(user -> notificationService.createNotification(
                        user,
                        senderName + " sent a new message in " + groupName + ".",
                        NotificationType.MESSAGE,
                        link
                ));
    }

    private String getGroupName(TravelGroup group) {
        if (group.getActivity() != null
                && group.getActivity().getTitle() != null
                && !group.getActivity().getTitle().isBlank()) {
            return group.getActivity().getTitle();
        }

        return "travel group #" + group.getId();
    }

    private String getFullName(User user) {
        String firstName = user.getFirstName() == null ? "" : user.getFirstName();
        String lastName = user.getLastName() == null ? "" : user.getLastName();
        String fullName = (firstName + " " + lastName).trim();

        if (fullName.isBlank()) {
            return user.getEmail() == null ? "Someone" : user.getEmail();
        }

        return fullName;
    }
}
package kdg.be.com.integration4.service;

import kdg.be.com.integration4.controller.exceptions.DuplicateResourceException;
import kdg.be.com.integration4.controller.exceptions.ResourceNotFoundException;
import kdg.be.com.integration4.controller.exceptions.UnauthorizedActionException;
import kdg.be.com.integration4.controller.exceptions.ValidationException;
import kdg.be.com.integration4.domain.Friend;
import kdg.be.com.integration4.domain.Notification;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.domain.enums.NotificationType;
import kdg.be.com.integration4.domain.enums.RelationshipStatus;
import kdg.be.com.integration4.repository.FriendRepository;
import kdg.be.com.integration4.repository.NotificationRepository;
import kdg.be.com.integration4.repository.UserRepository;
import kdg.be.com.integration4.security.AuthenticatedUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FriendService {

    private final FriendRepository friendRepository;
    private final UserRepository userRepository;
    private final AuthenticatedUserService authenticatedUserService;
    private final NotificationRepository notificationRepository;

    public FriendService(FriendRepository friendRepository,
                         UserRepository userRepository,
                         AuthenticatedUserService authenticatedUserService,
                         NotificationRepository notificationRepository) {
        this.friendRepository = friendRepository;
        this.userRepository = userRepository;
        this.authenticatedUserService = authenticatedUserService;
        this.notificationRepository = notificationRepository;
    }

    @Transactional
    public void sendFriendRequest(Long receiverId) {
        User sender = authenticatedUserService.getCurrentUser();
        User receiver = userRepository.findById(receiverId).orElseThrow(() -> new ResourceNotFoundException("Receiver not found."));

        if (sender.getId().equals(receiver.getId())) {
            throw new ValidationException("You cannot send a friend request to yourself.");
        }

        if (friendRepository.findBetweenUsers(sender, receiver).isPresent()) {
            throw new DuplicateResourceException("A relationship between these users already exists.");
        }

        Friend friend = new Friend();
        friend.setSender(sender);
        friend.setReceiver(receiver);
        friend.setRelationshipStatus(RelationshipStatus.PENDING);
        friend.setCreatedAt(LocalDateTime.now());

        friendRepository.save(friend);

        Notification notification = new Notification();

        notification.setUser(receiver);
        notification.setContent(
                sender.getFirstName() + " sent you a friend request"
        );
        notification.setNotificationType(NotificationType.FRIEND_REQUEST);
        notification.setLink("/profile/" + sender.getId());
        notification.setReceivedAt(LocalDateTime.now());
        notification.setRead(false);

        notificationRepository.save(notification);

    }

    @Transactional
    public void acceptRequest(Long friendId) {
        User currentUser = authenticatedUserService.getCurrentUser();

        Friend friend = friendRepository.findById(friendId).orElseThrow(() -> new ResourceNotFoundException("Friend request not found."));

        if (!friend.getReceiver().getId().equals(currentUser.getId())) {
            throw new UnauthorizedActionException("This is not your friend request.");
        }

        friend.setRelationshipStatus(RelationshipStatus.ACCEPTED);

        friendRepository.save(friend);

        Notification notification = new Notification();

        notification.setUser(friend.getSender());
        notification.setContent(
                currentUser.getFirstName() + " accepted your friend request"
        );
        notification.setNotificationType(NotificationType.FRIEND_ACCEPTED);
        notification.setLink("/profile/" + currentUser.getId());
        notification.setReceivedAt(LocalDateTime.now());
        notification.setRead(false);

        notificationRepository.save(notification);
    }

    @Transactional
    public void declineRequest(Long friendId) {
        User currentUser = authenticatedUserService.getCurrentUser();

        Friend friend = friendRepository.findById(friendId).orElseThrow(() -> new ResourceNotFoundException("Friend request not found."));

        if (!friend.getReceiver().getId().equals(currentUser.getId())) {
            throw new UnauthorizedActionException("This is not your friend request.");
        }

        friend.setRelationshipStatus(RelationshipStatus.DECLINED);
    }

    @Transactional(readOnly = true)
    public List<Friend> getFriends() {
        User currentUser = authenticatedUserService.getCurrentUser();
        return friendRepository.findFriends(currentUser, RelationshipStatus.ACCEPTED);
    }

    @Transactional(readOnly = true)
    public List<Friend> getIncomingRequests() {
        User currentUser = authenticatedUserService.getCurrentUser();
        return friendRepository.findIncoming(currentUser, RelationshipStatus.PENDING);
    }

    @Transactional(readOnly = true)
    public List<Friend> getOutgoingRequests() {
        User currentUser = authenticatedUserService.getCurrentUser();
        return friendRepository.findOutgoing(currentUser, RelationshipStatus.PENDING);
    }

    @Transactional(readOnly = true)
    public Map<Long, String> getRelationshipStatuses() {

        User currentUser = authenticatedUserService.getCurrentUser();

        List<Friend> relationships =
                friendRepository.findAllRelationships(currentUser);

        Map<Long, String> statuses = new HashMap<>();

        for (Friend f : relationships) {

            Long otherId;

            if (f.getSender().getId().equals(currentUser.getId())) {
                otherId = f.getReceiver().getId();
            } else {
                otherId = f.getSender().getId();
            }

            String status = switch (f.getRelationshipStatus()) {
                case ACCEPTED -> "FRIENDS";
                case PENDING -> f.getSender().getId().equals(currentUser.getId())
                        ? "OUTGOING"
                        : "INCOMING";
                default -> "NONE";
            };

            statuses.put(otherId, status);
        }

        return statuses;
    }

    @Transactional(readOnly = true)
    public String getRelationshipStatus(Long userId) {
        return getRelationshipStatuses().getOrDefault(userId, "NONE");
    }

    @Transactional
    public void removeFriend(Long userId) {
        User currentUser = authenticatedUserService.getCurrentUser();

        if (currentUser.getId().equals(userId)) {
            throw new ValidationException("You cannot remove yourself.");
        }

        User other = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        Friend friend = friendRepository.findBetweenUsers(currentUser, other)
                .orElseThrow(() -> new ResourceNotFoundException("Friend relationship not found."));

        friendRepository.delete(friend);
    }

    @Transactional(readOnly = true)
    public Long getIncomingRequestId(Long userId) {
        User currentUser = authenticatedUserService.getCurrentUser();
        User other = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        return friendRepository.findBetweenUsers(currentUser, other)
                .filter(f -> f.getRelationshipStatus() == RelationshipStatus.PENDING)
                .filter(f -> f.getReceiver().getId().equals(currentUser.getId()))
                .map(Friend::getId)
                .orElse(null);
    }

    @Transactional
    public void addToFavorites(Long userId) {

        User currentUser = authenticatedUserService.getCurrentUser();

        User other = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found."));
        Friend friend = friendRepository.findBetweenUsers(currentUser, other).orElseThrow(() -> new ResourceNotFoundException("Friend relationship not found."));

        friend.setFavorite(true);
    }

    @Transactional
    public void removeFromFavorites(Long userId) {

        User currentUser = authenticatedUserService.getCurrentUser();

        User other = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found."));
        Friend friend = friendRepository.findBetweenUsers(currentUser, other).orElseThrow(() -> new ResourceNotFoundException("Friend relationship not found."));

        friend.setFavorite(false);
    }

    @Transactional(readOnly = true)
    public List<Friend> getFavoriteFriends() {

        User currentUser = authenticatedUserService.getCurrentUser();

        return friendRepository.findFavoriteFriends(currentUser, RelationshipStatus.ACCEPTED);
    }
}
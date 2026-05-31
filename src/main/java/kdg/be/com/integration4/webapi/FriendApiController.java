package kdg.be.com.integration4.webapi;

import kdg.be.com.integration4.domain.Friend;
import kdg.be.com.integration4.domain.enums.NotificationType;
import kdg.be.com.integration4.service.FriendService;
import kdg.be.com.integration4.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/friends")
public class FriendApiController {

    private final FriendService friendService;
    private final NotificationService notificationService;

    public FriendApiController(FriendService friendService,
                               NotificationService notificationService) {
        this.friendService = friendService;
        this.notificationService = notificationService;
    }

    @PostMapping("/request/{userId}")
    public ResponseEntity<String> sendRequest(@PathVariable Long userId) {
        Friend friend = friendService.sendFriendRequest(userId);

        notificationService.createNotification(
                friend.getReceiver(),
                friend.getSender().getFirstName() + " sent you a friend request",
                NotificationType.FRIEND_REQUEST,
                "/profile/" + friend.getSender().getId()
        );

        return ResponseEntity.ok("OUTGOING");
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> removeFriend(@PathVariable Long userId) {
        friendService.removeFriend(userId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{userId}/favorite")
    public ResponseEntity<Void> addToFavorites(
            @PathVariable Long userId
    ) {

        friendService.addToFavorites(userId);

        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{userId}/favorite")
    public ResponseEntity<Void> removeFromFavorites(
            @PathVariable Long userId
    ) {

        friendService.removeFromFavorites(userId);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{friendId}/accept")
    public ResponseEntity<Void> acceptRequest(
            @PathVariable Long friendId
    ) {
        friendService.acceptRequest(friendId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{friendId}/decline")
    public ResponseEntity<Void> declineRequest(
            @PathVariable Long friendId
    ) {
        friendService.declineRequest(friendId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/request/{userId}")
    public ResponseEntity<Void> cancelRequest(
            @PathVariable Long userId
    ) {
        friendService.removeFriend(userId);
        return ResponseEntity.noContent().build();
    }
}
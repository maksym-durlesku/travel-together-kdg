package kdg.be.com.integration4.webapi;

import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.service.NotificationService;
import kdg.be.com.integration4.service.UserService;
import kdg.be.com.integration4.util.ActiveChatTracker;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/presence")
public class PresenceApiController {

    private final ActiveChatTracker tracker;
    private final UserService userService;
    private final NotificationService notificationService;

    public PresenceApiController(ActiveChatTracker tracker, UserService userService, NotificationService notificationService) {
        this.tracker = tracker;
        this.userService = userService;
        this.notificationService = notificationService;
    }

    @PostMapping("/chat/{chatId}")
    @Transactional
    public ResponseEntity<Void> enterChat(@PathVariable Long chatId) {
        User user = userService.getCurrentUser();
        tracker.setActive(user.getId(), "chat:" + chatId);
        // Delete any unread message notifications for this chat
        notificationService.deleteUnreadMessageNotificationsForLink(
                user.getId(), "/chats/" + chatId
        );
        return ResponseEntity.ok().build();
    }

    @PostMapping("/group/{groupId}")
    @Transactional
    public ResponseEntity<Void> enterGroupChat(@PathVariable Long groupId) {
        User user = userService.getCurrentUser();
        tracker.setActive(user.getId(), "group:" + groupId);
        // Delete any unread message notifications for this group chat
        notificationService.deleteUnreadMessageNotificationsForLink(
                user.getId(), "/travel-groups/" + groupId + "/chat"
        );
        return ResponseEntity.ok().build();
    }

    @PostMapping("/leave")
    public ResponseEntity<Void> leave() {
        tracker.clearActive(userService.getCurrentUser().getId());
        return ResponseEntity.ok().build();
    }
}

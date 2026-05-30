package kdg.be.com.integration4.webapi;

import kdg.be.com.integration4.service.UserService;
import kdg.be.com.integration4.util.ActiveChatTracker;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/presence")
public class PresenceApiController {

    private final ActiveChatTracker tracker;
    private final UserService userService;

    public PresenceApiController(ActiveChatTracker tracker, UserService userService) {
        this.tracker = tracker;
        this.userService = userService;
    }

    @PostMapping("/chat/{chatId}")
    public ResponseEntity<Void> enterChat(@PathVariable Long chatId) {
        tracker.setActive(userService.getCurrentUser().getId(), "chat:" + chatId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/group/{groupId}")
    public ResponseEntity<Void> enterGroupChat(@PathVariable Long groupId) {
        tracker.setActive(userService.getCurrentUser().getId(), "group:" + groupId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/leave")
    public ResponseEntity<Void> leave() {
        tracker.clearActive(userService.getCurrentUser().getId());
        return ResponseEntity.ok().build();
    }
}

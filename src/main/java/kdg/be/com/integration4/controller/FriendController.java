package kdg.be.com.integration4.controller;

import kdg.be.com.integration4.domain.Friend;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.domain.enums.NotificationType;
import kdg.be.com.integration4.service.FriendService;
import kdg.be.com.integration4.service.NotificationService;
import kdg.be.com.integration4.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/friends")
public class FriendController {
    private final FriendService friendService;
    private final UserService userService;

    public FriendController(FriendService friendService,
                            UserService userService) {
        this.friendService = friendService;
        this.userService = userService;
    }

    @PostMapping("/request/{userId}")
    public String sendRequest(@PathVariable Long userId) {
        friendService.sendFriendRequest(userId);
        return "redirect:/users";
    }

    @PostMapping("/accept/{friendId}")
    public String accept(@PathVariable Long friendId) {
        friendService.acceptRequest(friendId);
        return "redirect:/friends";
    }

    @PostMapping("/decline/{friendId}")
    public String decline(@PathVariable Long friendId) {
        friendService.declineRequest(friendId);
        return "redirect:/friends";
    }

    @GetMapping
    public String friendsPage(Model model) {
        List<Friend> friends = friendService.getFriends();
        List<Friend> favoriteFriends = friendService.getFavoriteFriends();
        List<Friend> incoming = friendService.getIncomingRequests();
        List<Friend> outgoing = friendService.getOutgoingRequests();

        User currentUser = userService.getCurrentUser();

        model.addAttribute("friends", friends);
        model.addAttribute("favoriteFriends", favoriteFriends);
        model.addAttribute("incomingRequests", incoming);
        model.addAttribute("outgoingRequests", outgoing);
        model.addAttribute("currentUserId", currentUser.getId());

        return "friends/friends";
    }

    @PostMapping("/remove/{userId}")
    public String remove(@PathVariable Long userId) {
        friendService.removeFriend(userId);
        return "redirect:/friends";
    }

    @PostMapping("/cancel/{userId}")
    public String cancel(@PathVariable Long userId) {
        friendService.removeFriend(userId);
        return "redirect:/friends";
    }
}
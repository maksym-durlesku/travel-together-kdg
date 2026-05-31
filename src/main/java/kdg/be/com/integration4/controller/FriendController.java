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
    private final NotificationService notificationService;
    private final UserService userService;

    public FriendController(FriendService friendService,
                            NotificationService notificationService,
                            UserService userService) {
        this.friendService = friendService;
        this.notificationService = notificationService;
        this.userService = userService;
    }

    @PostMapping("/request/{userId}")
    public String sendRequest(@PathVariable Long userId) {
        Friend friend = friendService.sendFriendRequest(userId);

        notificationService.createNotification(
                friend.getReceiver(),
                friend.getSender().getFirstName() + " sent you a friend request",
                NotificationType.FRIEND_REQUEST,
                "/profile/" + friend.getSender().getId()
        );

        return "redirect:/users";
    }

    @PostMapping("/accept/{friendId}")
    public String accept(@PathVariable Long friendId) {
        try {
            Friend friend = friendService.acceptRequest(friendId);

            notificationService.createNotification(
                    friend.getSender(),
                    friend.getReceiver().getFirstName() + " accepted your friend request",
                    NotificationType.FRIEND_ACCEPTED,
                    "/profile/" + friend.getReceiver().getId()
            );

            return "redirect:/friends";

        } catch (Exception e) {
            return "redirect:/profile";
        }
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
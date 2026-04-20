package kdg.be.com.integration4.controller;

import kdg.be.com.integration4.domain.Chat;
import kdg.be.com.integration4.domain.Message;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.service.ChatService;
import kdg.be.com.integration4.service.MessageService;
import kdg.be.com.integration4.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Controller
@RequestMapping("/chats")
public class ChatController {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    private final ChatService chatService;
    private final MessageService messageService;
    private final UserService userService;

    public ChatController(ChatService chatService,
                          MessageService messageService,
                          UserService userService) {
        this.chatService = chatService;
        this.messageService = messageService;
        this.userService = userService;
    }

    @GetMapping("/start")
    public String startChat(@RequestParam Long userId) {
        Chat chat = chatService.getOrCreateDirectChat(userId);
        return "redirect:/chats/" + chat.getId();
    }

    @GetMapping("/{chatId}")
    @Transactional(readOnly = true)
    public String getChat(@PathVariable Long chatId, Model model) {
        User currentUser = userService.getCurrentUser();
        Chat chat = chatService.getChatForCurrentUser(chatId);
        User selectedUser = chatService.getOtherUser(chat, currentUser);
        List<Message> messages = messageService.getMessagesForChat(chatId);

        model.addAttribute("chatId", chat.getId());
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("selectedUser", selectedUser);
        model.addAttribute("messages", messages.stream()
                .map(message -> new ChatMessageViewModel(
                        message.getId(),
                        message.getSender().getId(),
                        message.getSender().getFirstName() + " " + message.getSender().getLastName(),
                        message.getContent(),
                        message.getSentAt().format(TIME_FORMATTER)
                ))
                .toList());

        return "chat";
    }

    @PostMapping("/{chatId}/messages")
    public String sendMessage(@PathVariable Long chatId,
                              @RequestParam String content) {
        Chat chat = chatService.getChatForCurrentUser(chatId);
        messageService.sendMessage(chat, content);
        return "redirect:/chats/" + chatId;
    }

    public static class ChatMessageViewModel {
        private final Long id;
        private final Long senderId;
        private final String senderName;
        private final String content;
        private final String time;

        public ChatMessageViewModel(Long id, Long senderId, String senderName, String content, String time) {
            this.id = id;
            this.senderId = senderId;
            this.senderName = senderName;
            this.content = content;
            this.time = time;
        }

        public Long getId() {
            return id;
        }

        public Long getSenderId() {
            return senderId;
        }

        public String getSenderName() {
            return senderName;
        }

        public String getContent() {
            return content;
        }

        public String getTime() {
            return time;
        }
    }
}
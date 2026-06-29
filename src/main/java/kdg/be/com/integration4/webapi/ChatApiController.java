package kdg.be.com.integration4.webapi;

import kdg.be.com.integration4.domain.Chat;
import kdg.be.com.integration4.domain.Message;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.service.ChatService;
import kdg.be.com.integration4.service.MessageService;
import kdg.be.com.integration4.service.UserService;
import kdg.be.com.integration4.webapi.dto.users.ChatMessageDto;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chats/{chatId}/messages")
public class ChatApiController {

    private final MessageService messageService;
    private final ChatService chatService;
    private final UserService userService;

    public ChatApiController(MessageService messageService,
                             ChatService chatService,
                             UserService userService) {
        this.messageService = messageService;
        this.chatService = chatService;
        this.userService = userService;
    }

    @GetMapping
    public List<ChatMessageDto> getMessages(@PathVariable Long chatId) {
        chatService.getChatForCurrentUser(chatId);

        return messageService.getMessagesForChat(chatId).stream()
                .map(m -> new ChatMessageDto(
                        m.getId(),
                        m.getContent(),
                        m.getSender().getFirstName() + " " + m.getSender().getLastName(),
                        m.getSender().getId(),
                        m.getSentAt()
                ))
                .toList();
    }

    @PostMapping
    public ChatMessageDto sendMessage(@PathVariable Long chatId,
                                      @RequestBody String content) {

        User currentUser = userService.getCurrentUser();
        Chat chat = chatService.getChatForCurrentUser(chatId);

        Message message = messageService.sendMessage(chat, currentUser, content);

        return new ChatMessageDto(
                message.getId(),
                message.getContent(),
                message.getSender().getFirstName() + " " + message.getSender().getLastName(),
                message.getSender().getId(),
                message.getSentAt()
        );
    }
}
package kdg.be.com.integration4.webapi;

import kdg.be.com.integration4.domain.Chat;
import kdg.be.com.integration4.domain.Message;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.service.ChatService;
import kdg.be.com.integration4.service.MessageService;
import kdg.be.com.integration4.service.UserService;
import kdg.be.com.integration4.webapi.dto.chat.ChatMessageDto;
import kdg.be.com.integration4.webapi.dto.chat.ChatMessageMapper;
import kdg.be.com.integration4.webapi.dto.chat.SendMessageDto;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chats/{chatId}/messages")
public class ChatApiController {

    private final MessageService messageService;
    private final ChatService chatService;
    private final UserService userService;
    private final ChatMessageMapper chatMessageMapper;

    public ChatApiController(
            MessageService messageService,
            ChatService chatService,
            UserService userService,
            ChatMessageMapper chatMessageMapper
    ) {
        this.messageService = messageService;
        this.chatService = chatService;
        this.userService = userService;
        this.chatMessageMapper = chatMessageMapper;
    }

    @GetMapping
    public List<ChatMessageDto> getMessages(
            @PathVariable Long chatId
    ) {
        chatService.getChatForCurrentUser(chatId);

        return messageService.getMessagesForChat(chatId)
                .stream()
                .map(chatMessageMapper::toDto)
                .toList();
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ChatMessageDto sendJsonMessage(
            @PathVariable Long chatId,
            @RequestBody SendMessageDto dto
    ) {
        return saveMessage(chatId, dto.content());
    }

    @PostMapping(consumes = MediaType.TEXT_PLAIN_VALUE)
    public ChatMessageDto sendPlainTextMessage(
            @PathVariable Long chatId,
            @RequestBody String content
    ) {
        return saveMessage(chatId, content);
    }

    private ChatMessageDto saveMessage(
            Long chatId,
            String content
    ) {
        User currentUser = userService.getCurrentUser();
        Chat chat = chatService.getChatForCurrentUser(chatId);

        Message message = messageService.sendMessage(
                chat,
                currentUser,
                content
        );

        return chatMessageMapper.toDto(message);
    }
}
package kdg.be.com.integration4.service;

import kdg.be.com.integration4.domain.Chat;
import kdg.be.com.integration4.domain.Message;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.repository.MessageRepository;
import kdg.be.com.integration4.security.AuthenticatedUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MessageService {

    private final MessageRepository messageRepository;
    private final AuthenticatedUserService authenticatedUserService;

    public MessageService(MessageRepository messageRepository,
                          AuthenticatedUserService authenticatedUserService) {
        this.messageRepository = messageRepository;
        this.authenticatedUserService = authenticatedUserService;
    }

    @Transactional(readOnly = true)
    public List<Message> getMessagesForChat(Long chatId) {
        return messageRepository.findAllByChatIdOrderBySentAtAsc(chatId);
    }

    @Transactional
    public Message sendMessage(Chat chat, String content) {
        User sender = authenticatedUserService.getCurrentUser();

        String trimmedContent = content == null ? "" : content.trim();
        if (trimmedContent.isBlank()) {
            throw new IllegalArgumentException("Message cannot be empty.");
        }

        Message message = new Message();
        message.setChat(chat);
        message.setSender(sender);
        message.setContent(trimmedContent);
        message.setSentAt(LocalDateTime.now());

        return messageRepository.save(message);
    }
}
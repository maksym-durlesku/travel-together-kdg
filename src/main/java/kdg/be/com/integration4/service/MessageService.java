package kdg.be.com.integration4.service;

import kdg.be.com.integration4.domain.Chat;
import kdg.be.com.integration4.domain.Message;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.domain.enums.NotificationType;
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
    private final NotificationService notificationService;

    public MessageService(MessageRepository messageRepository,
                          AuthenticatedUserService authenticatedUserService,
                          NotificationService notificationService) {
        this.messageRepository = messageRepository;
        this.authenticatedUserService = authenticatedUserService;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public List<Message> getMessagesForChat(Long chatId) {
        return messageRepository.findAllByChatIdOrderBySentAtAsc(chatId);
    }

    public void sendMessage(Chat chat, String content) {
        User sender = authenticatedUserService.getCurrentUser();

        Message message = new Message();
        message.setChat(chat);
        message.setContent(content);
        message.setSender(sender);
        message.setSentAt(LocalDateTime.now());

        messageRepository.save(message);

        User receiver = chat.getUserOne().getId().equals(sender.getId())
                ? chat.getUserTwo()
                : chat.getUserOne();

        // CHECK HOW NOTIFICATIONS WORKS
//        User receiver = sender;

        notificationService.createNotification(
                receiver,
                sender.getFirstName() + " sent you a message",
                NotificationType.MESSAGE,
                "/chats/" + chat.getId()
        );
    }
}
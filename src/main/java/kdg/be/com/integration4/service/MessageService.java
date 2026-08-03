package kdg.be.com.integration4.service;

import kdg.be.com.integration4.controller.exceptions.ValidationException;
import kdg.be.com.integration4.domain.Chat;
import kdg.be.com.integration4.domain.Message;
import kdg.be.com.integration4.domain.Notification;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.domain.enums.NotificationType;
import kdg.be.com.integration4.repository.MessageRepository;
import kdg.be.com.integration4.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MessageService {

    private final MessageRepository messageRepository;
    private final NotificationRepository notificationRepository;

    public MessageService(
            MessageRepository messageRepository,
            NotificationRepository notificationRepository
    ) {
        this.messageRepository = messageRepository;
        this.notificationRepository = notificationRepository;
    }

    @Transactional(readOnly = true)
    public List<Message> getMessagesForChat(Long chatId) {
        return messageRepository.findAllByChatIdOrderBySentAtAsc(chatId);
    }

    @Transactional
    public Message sendMessage(Chat chat, User sender, String content) {
        if (content == null || content.isBlank()) {
            throw new ValidationException("Message cannot be empty.");
        }

        Message message = new Message();
        message.setChat(chat);
        message.setSender(sender);
        message.setContent(content);
        message.setSentAt(LocalDateTime.now());

        messageRepository.save(message);

        User receiver = chat.getUserOne().getId().equals(sender.getId())
                ? chat.getUserTwo()
                : chat.getUserOne();

        Notification notification = new Notification();
        notification.setUser(receiver);
        notification.setContent(sender.getFirstName() + " sent you a message");
        notification.setNotificationType(NotificationType.MESSAGE);
        notification.setLink("/chats/" + chat.getId());
        notification.setReceivedAt(LocalDateTime.now());
        notification.setRead(false);

        notificationRepository.save(notification);

        return message;
    }

    @Transactional
    public void deleteMessagesByChatId(Long chatId) {
        messageRepository.deleteByChat_Id(chatId);
    }
}
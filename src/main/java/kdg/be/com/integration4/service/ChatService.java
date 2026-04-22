package kdg.be.com.integration4.service;

import kdg.be.com.integration4.domain.Chat;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.repository.ChatRepository;
import kdg.be.com.integration4.repository.FriendRepository;
import kdg.be.com.integration4.repository.MessageRepository;
import kdg.be.com.integration4.repository.UserRepository;
import kdg.be.com.integration4.security.AuthenticatedUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ChatService {

    private final ChatRepository chatRepository;
    private final AuthenticatedUserService authenticatedUserService;
    private final MessageRepository messageRepository;
    private final FriendRepository friendRepository;
    private final UserRepository userRepository;

    public ChatService(ChatRepository chatRepository,
                       AuthenticatedUserService authenticatedUserService,
                       MessageRepository messageRepository,
                       FriendRepository friendRepository,
                       UserRepository userRepository) {
        this.chatRepository = chatRepository;
        this.authenticatedUserService = authenticatedUserService;
        this.messageRepository = messageRepository;
        this.friendRepository = friendRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Chat getOrCreateDirectChat(Long otherUserId) {
        User currentUser = authenticatedUserService.getCurrentUser();
        User otherUser = userRepository.findById(otherUserId)
                .orElseThrow(() -> new IllegalArgumentException());

        if (currentUser.getId().equals(otherUser.getId())) {
            throw new IllegalArgumentException("You cannot create a chat with yourself.");
        }

        if (friendRepository.areFriends(currentUser, otherUser).isEmpty()) {
            throw new IllegalArgumentException("You can chat only with friends.");
        }

        User userOne = currentUser.getId() < otherUser.getId() ? currentUser : otherUser;
        User userTwo = currentUser.getId() < otherUser.getId() ? otherUser : currentUser;

        return chatRepository.findDirectChat(userOne.getId(), userTwo.getId())
                .orElseGet(() -> {
                    Chat chat = new Chat();
                    chat.setUserOne(userOne);
                    chat.setUserTwo(userTwo);
                    chat.setCreatedAt(LocalDateTime.now());
                    return chatRepository.save(chat);
                });
    }

    @Transactional(readOnly = true)
    public Chat getChatForCurrentUser(Long chatId) {
        User currentUser = authenticatedUserService.getCurrentUser();

        return chatRepository.findByIdAndParticipantId(chatId, currentUser.getId())
                .orElseThrow(() -> new IllegalArgumentException("Chat not found."));
    }

    @Transactional(readOnly = true)
    public User getOtherUser(Chat chat, User currentUser) {
        if (chat.getUserOne().getId().equals(currentUser.getId())) {
            return chat.getUserTwo();
        }
        return chat.getUserOne();
    }

    public List<Chat> getChatsForUser(Long userId) {
        return chatRepository.findAllUserChats(userId);
    }

    public void save(Chat chat) {
        chatRepository.save(chat);
    }

    @Transactional
    public void deleteChat(Chat chat, User currentUser) {
        if (!chat.getUserOne().getId().equals(currentUser.getId()) &&
                !chat.getUserTwo().getId().equals(currentUser.getId())) {
            throw new IllegalArgumentException();
        }

        messageRepository.deleteByChat_Id(chat.getId());
        chatRepository.delete(chat);
    }
}
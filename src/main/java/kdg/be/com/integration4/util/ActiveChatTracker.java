package kdg.be.com.integration4.util;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ActiveChatTracker {

    // userId -> "chat:chatId" or "group:groupId"
    private final Map<Long, String> activeChats = new ConcurrentHashMap<>();

    public void setActive(Long userId, String key) {
        activeChats.put(userId, key);
    }

    public void clearActive(Long userId) {
        activeChats.remove(userId);
    }

    public boolean isViewingChat(Long userId, Long chatId) {
        return ("chat:" + chatId).equals(activeChats.get(userId));
    }

    public boolean isViewingGroupChat(Long userId, Long groupId) {
        return ("group:" + groupId).equals(activeChats.get(userId));
    }
}
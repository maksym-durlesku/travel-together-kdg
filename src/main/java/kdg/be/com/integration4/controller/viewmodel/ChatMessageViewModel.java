package kdg.be.com.integration4.controller.viewmodel;

public class ChatMessageViewModel {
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
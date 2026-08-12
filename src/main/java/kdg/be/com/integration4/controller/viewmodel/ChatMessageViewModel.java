package kdg.be.com.integration4.controller.viewmodel;

public record ChatMessageViewModel(Long id, Long senderId, String senderName, String content, String time) {
}
package kdg.be.com.integration4.webapi.dto.chat;

import kdg.be.com.integration4.domain.Message;
import org.springframework.stereotype.Component;

@Component
public class ChatMessageMapper {

    public ChatMessageDto toDto(Message message) {
        return new ChatMessageDto(
                message.getId(),
                message.getContent(),
                message.getSender().getFirstName()
                        + " "
                        + message.getSender().getLastName(),
                message.getSender().getId(),
                message.getSentAt()
        );
    }
}
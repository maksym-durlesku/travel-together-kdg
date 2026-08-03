package kdg.be.com.integration4.webapi.dto.travelGroup;

import kdg.be.com.integration4.domain.TravelGroupMessage;
import org.springframework.stereotype.Component;

@Component
public class TravelGroupMessageMapper {

    public TravelGroupMessageDto toDto(TravelGroupMessage message) {
        return new TravelGroupMessageDto(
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
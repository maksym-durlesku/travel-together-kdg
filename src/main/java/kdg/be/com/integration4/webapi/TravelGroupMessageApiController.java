package kdg.be.com.integration4.webapi;

import kdg.be.com.integration4.domain.TravelGroupMessage;
import kdg.be.com.integration4.service.TravelGroupMessageService;
import kdg.be.com.integration4.webapi.dto.travelGroup.TravelGroupMessageDto;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/travel-groups/{groupId}/messages")
public class TravelGroupMessageApiController {

    private final TravelGroupMessageService messageService;

    public TravelGroupMessageApiController(TravelGroupMessageService messageService) {
        this.messageService = messageService;
    }

    @GetMapping
    public List<TravelGroupMessageDto> getMessages(@PathVariable Long groupId) {
        return messageService.getMessages(groupId).stream()
                .map(m -> new TravelGroupMessageDto(
                        m.getId(),
                        m.getContent(),
                        m.getSeiwebfiunder().getFirstName() + " " + m.getSender().getLastName(),
                        m.getSender().getId(),
                        m.getSentAt()
                ))
                .toList();
    }

    @PostMapping
    public TravelGroupMessageDto sendMessage(@PathVariable Long groupId,
                                             @RequestBody String content) {

        TravelGroupMessage message = messageService.sendMessageAndReturn(groupId, content);

        return new TravelGroupMessageDto(
                message.getId(),
                message.getContent(),
                message.getSender().getFirstName() + " " + message.getSender().getLastName(),
                message.getSender().getId(),
                message.getSentAt()
        );
    }
}
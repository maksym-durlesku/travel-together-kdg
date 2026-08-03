package kdg.be.com.integration4.webapi;

import kdg.be.com.integration4.domain.TravelGroupMessage;
import kdg.be.com.integration4.service.TravelGroupMessageService;
import kdg.be.com.integration4.webapi.dto.chat.SendMessageDto;
import kdg.be.com.integration4.webapi.dto.travelGroup.TravelGroupMessageDto;
import kdg.be.com.integration4.webapi.dto.travelGroup.TravelGroupMessageMapper;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/travel-groups/{groupId}/messages")
public class TravelGroupMessageApiController {

    private final TravelGroupMessageService messageService;
    private final TravelGroupMessageMapper messageMapper;

    public TravelGroupMessageApiController(TravelGroupMessageService messageService,
                                           TravelGroupMessageMapper messageMapper) {
        this.messageService = messageService;
        this.messageMapper = messageMapper;
    }

    @GetMapping
    public List<TravelGroupMessageDto> getMessages(@PathVariable Long groupId) {
        return messageService.getMessages(groupId).stream()
                .map(messageMapper::toDto)
                .toList();
    }

    @PostMapping
    public TravelGroupMessageDto sendMessage(@PathVariable Long groupId, @RequestBody SendMessageDto dto) {
        TravelGroupMessage message = messageService.sendMessageAndReturn(
                        groupId,
                        dto.content()
                );
        return messageMapper.toDto(message);
    }
}
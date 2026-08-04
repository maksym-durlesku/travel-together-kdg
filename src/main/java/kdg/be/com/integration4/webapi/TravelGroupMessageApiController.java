package kdg.be.com.integration4.webapi;

import kdg.be.com.integration4.domain.TravelGroupMessage;
import kdg.be.com.integration4.service.TravelGroupMessageService;
import kdg.be.com.integration4.webapi.dto.chat.SendMessageDto;
import kdg.be.com.integration4.webapi.dto.travelGroup.TravelGroupMessageDto;
import kdg.be.com.integration4.webapi.dto.travelGroup.TravelGroupMessageMapper;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/travel-groups/{groupId}/messages")
public class TravelGroupMessageApiController {

    private final TravelGroupMessageService messageService;
    private final TravelGroupMessageMapper messageMapper;

    public TravelGroupMessageApiController(
            TravelGroupMessageService messageService,
            TravelGroupMessageMapper messageMapper
    ) {
        this.messageService = messageService;
        this.messageMapper = messageMapper;
    }

    @GetMapping
    public List<TravelGroupMessageDto> getMessages(
            @PathVariable Long groupId
    ) {
        return messageService.getMessages(groupId)
                .stream()
                .map(messageMapper::toDto)
                .toList();
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public TravelGroupMessageDto sendJsonMessage(
            @PathVariable Long groupId,
            @RequestBody SendMessageDto dto
    ) {
        return saveMessage(groupId, dto.content());
    }

    @PostMapping(consumes = MediaType.TEXT_PLAIN_VALUE)
    public TravelGroupMessageDto sendPlainTextMessage(
            @PathVariable Long groupId,
            @RequestBody String content
    ) {
        return saveMessage(groupId, content);
    }

    private TravelGroupMessageDto saveMessage(
            Long groupId,
            String content
    ) {
        TravelGroupMessage message =
                messageService.sendMessageAndReturn(
                        groupId,
                        content
                );

        return messageMapper.toDto(message);
    }
}
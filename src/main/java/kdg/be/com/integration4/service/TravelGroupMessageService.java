package kdg.be.com.integration4.service;

import kdg.be.com.integration4.domain.TravelGroup;
import kdg.be.com.integration4.domain.TravelGroupMessage;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.repository.TravelGroupMemberRepository;
import kdg.be.com.integration4.repository.TravelGroupMessageRepository;
import kdg.be.com.integration4.repository.TravelGroupRepository;
import kdg.be.com.integration4.security.AuthenticatedUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TravelGroupMessageService {

    private final TravelGroupMessageRepository messageRepository;
    private final TravelGroupRepository travelGroupRepository;
    private final TravelGroupMemberRepository memberRepository;
    private final AuthenticatedUserService authenticatedUserService;

    public TravelGroupMessageService(TravelGroupMessageRepository messageRepository,
                                     TravelGroupRepository travelGroupRepository,
                                     AuthenticatedUserService authenticatedUserService,
                                     TravelGroupMemberRepository memberRepository) {
        this.messageRepository = messageRepository;
        this.travelGroupRepository = travelGroupRepository;
        this.authenticatedUserService = authenticatedUserService;
        this.memberRepository = memberRepository;
    }

    @Transactional(readOnly = true)
    public List<TravelGroupMessage> getMessages(Long groupId) {
        TravelGroup group = travelGroupRepository.findById(groupId)
                .orElseThrow(() -> new IllegalArgumentException("Group not found"));

        User currentUser = authenticatedUserService.getCurrentUser();

        boolean isMember = memberRepository.isUserInGroup(
                currentUser.getId(), groupId
        );

        if (!isMember) {
            throw new IllegalStateException("Access denied");
        }

        return messageRepository.findByTravelGroupOrderBySentAt(group);
    }

    @Transactional
    public TravelGroupMessage sendMessageAndReturn(Long groupId, String content) {
        User currentUser = authenticatedUserService.getCurrentUser();

        boolean isMember = memberRepository.isUserInGroup(
                currentUser.getId(), groupId
        );

        if (!isMember) {
            throw new IllegalStateException("Access denied");
        }

        TravelGroup group = travelGroupRepository.findById(groupId)
                .orElseThrow(() -> new IllegalArgumentException("Group not found"));

        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Empty message");
        }

        TravelGroupMessage message = new TravelGroupMessage();
        message.setTravelGroup(group);
        message.setSender(currentUser);
        message.setContent(content);
        message.setSentAt(LocalDateTime.now());

        return messageRepository.save(message);
    }
}
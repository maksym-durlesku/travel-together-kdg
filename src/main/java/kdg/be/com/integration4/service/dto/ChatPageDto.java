package kdg.be.com.integration4.service.dto;

import kdg.be.com.integration4.controller.viewmodel.ChatMessageViewModel;
import kdg.be.com.integration4.domain.User;

import java.util.List;

public record ChatPageDto(
        Long chatId,
        User currentUser,
        User selectedUser,
        List<ChatMessageViewModel> messages
) {}

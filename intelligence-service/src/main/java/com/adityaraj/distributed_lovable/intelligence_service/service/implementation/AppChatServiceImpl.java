package com.adityaraj.distributed_lovable.intelligence_service.service.implementation;


import com.adityaraj.distributed_lovable.common_lib.security.AuthUtil;
import com.adityaraj.distributed_lovable.intelligence_service.dto.appChat.AppChatMessageResponse;
import com.adityaraj.distributed_lovable.intelligence_service.entity.AppChatMessage;
import com.adityaraj.distributed_lovable.intelligence_service.entity.AppChatSession;
import com.adityaraj.distributed_lovable.intelligence_service.entity.AppChatSessionId;
import com.adityaraj.distributed_lovable.intelligence_service.mapper.AppChatMessageMapper;
import com.adityaraj.distributed_lovable.intelligence_service.repository.AppChatMessageRepository;
import com.adityaraj.distributed_lovable.intelligence_service.repository.AppChatSessionRepository;
import com.adityaraj.distributed_lovable.intelligence_service.service.contract.AppChatService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class AppChatServiceImpl implements AppChatService {

    AppChatMessageRepository appChatMessageRepository;
    AppChatSessionRepository appChatSessionRepository;
    AppChatMessageMapper appChatMessageMapper;
    AuthUtil authUtil;

    @Override
    public List<AppChatMessageResponse> getProjectChatHistory(Long projectId) {
        Long userId = authUtil.getCurrentUserId();
        AppChatSession appChatSession = appChatSessionRepository.getReferenceById(
                new AppChatSessionId(projectId, userId)
        );
        List<AppChatMessage> appChatMessageList = appChatMessageRepository.findByChatSession(appChatSession);
        return appChatMessageMapper.fromListOfAppChatMessages(appChatMessageList);
    }
}

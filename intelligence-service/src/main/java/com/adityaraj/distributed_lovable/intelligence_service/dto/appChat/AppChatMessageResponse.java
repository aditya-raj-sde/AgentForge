package com.adityaraj.distributed_lovable.intelligence_service.dto.appChat;


import com.adityaraj.distributed_lovable.common_lib.enums.MessageRole;

import java.time.Instant;
import java.util.List;


public record AppChatMessageResponse(
        Long id,
        MessageRole role,
        List<AppChatEventResponse> events,
        String content,
        Integer tokensUsed,
        Instant createdAt

) {
}
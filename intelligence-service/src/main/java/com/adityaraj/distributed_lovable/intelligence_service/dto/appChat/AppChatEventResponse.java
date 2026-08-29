package com.adityaraj.distributed_lovable.intelligence_service.dto.appChat;


import com.adityaraj.distributed_lovable.common_lib.enums.AppChatMessageAssistantEventType;

public record AppChatEventResponse(
        Long id,
        AppChatMessageAssistantEventType type,
        Integer sequenceOrder,
        String content,
        String filePath,
        String metadata
) {
}


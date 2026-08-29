package com.adityaraj.distributed_lovable.intelligence_service.service.contract;



import com.adityaraj.distributed_lovable.intelligence_service.dto.appChat.AppChatMessageResponse;

import java.util.List;

public interface AppChatService {
    List<AppChatMessageResponse> getProjectChatHistory(Long projectId);
}

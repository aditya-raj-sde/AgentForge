package com.adityaraj.distributed_lovable.intelligence_service.service.contract;

import com.adityaraj.distributed_lovable.intelligence_service.dto.appChat.StreamResponse;
import reactor.core.publisher.Flux;

public interface AiGenerationService {
    Flux<StreamResponse> streamResponse(String message, Long projectId);
}

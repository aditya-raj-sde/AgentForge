package com.adityaraj.distributed_lovable.intelligence_service.controller;



import com.adityaraj.distributed_lovable.intelligence_service.dto.appChat.AppChatMessageResponse;
import com.adityaraj.distributed_lovable.intelligence_service.dto.appChat.AppChatRequest;
import com.adityaraj.distributed_lovable.intelligence_service.dto.appChat.StreamResponse;
//com.adityaraj.distributed_lovable.intelligence_service.dto.appChat.StreamResponse
import com.adityaraj.distributed_lovable.intelligence_service.service.contract.AiGenerationService;
import com.adityaraj.distributed_lovable.intelligence_service.service.contract.AppChatService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
@RequestMapping("/chat")
public class AppChatController {

    AiGenerationService aiGenerationService;
    AppChatService appChatService;

    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<StreamResponse>> streamChat(
            @RequestBody AppChatRequest request) {
        return aiGenerationService.streamResponse(request.message(), request.projectId())
                .map(data -> ServerSentEvent.<StreamResponse>builder()
                        .data(data)
                        .build());
    }

    @GetMapping("/projects/{projectId}")
    public ResponseEntity<List<AppChatMessageResponse>> getChatHistory(
            @PathVariable Long projectId) {
        return ResponseEntity.ok(appChatService.getProjectChatHistory(projectId));
    }
}

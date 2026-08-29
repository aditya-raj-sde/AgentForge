package com.adityaraj.distributed_lovable.intelligence_service.service.implementation;

import com.adityaraj.distributed_lovable.common_lib.enums.AppChatMessageAssistantEventStatus;
import com.adityaraj.distributed_lovable.common_lib.enums.AppChatMessageAssistantEventType;
import com.adityaraj.distributed_lovable.common_lib.enums.MessageRole;
import com.adityaraj.distributed_lovable.common_lib.event.FileStoreRequestEvent;
import com.adityaraj.distributed_lovable.common_lib.security.AuthUtil;
import com.adityaraj.distributed_lovable.intelligence_service.client.WorkspaceClient;
import com.adityaraj.distributed_lovable.intelligence_service.dto.appChat.StreamResponse;
import com.adityaraj.distributed_lovable.intelligence_service.entity.AppChatMessageAssistantEvent;
import com.adityaraj.distributed_lovable.intelligence_service.entity.AppChatMessage;
import com.adityaraj.distributed_lovable.intelligence_service.entity.AppChatSession;
import com.adityaraj.distributed_lovable.intelligence_service.entity.AppChatSessionId;
import com.adityaraj.distributed_lovable.intelligence_service.llm.LlmResponseParser;
import com.adityaraj.distributed_lovable.intelligence_service.llm.PromptUtils.prompts.SystemPrompts;
import com.adityaraj.distributed_lovable.intelligence_service.llm.advisors.FileTreeContextAdvisor;
import com.adityaraj.distributed_lovable.intelligence_service.llm.tools.CodeGenerationTools;
import com.adityaraj.distributed_lovable.intelligence_service.llm.tools.DependencyPromptTools;
import com.adityaraj.distributed_lovable.intelligence_service.repository.AppChatEventRepository;
import com.adityaraj.distributed_lovable.intelligence_service.repository.AppChatMessageRepository;
import com.adityaraj.distributed_lovable.intelligence_service.repository.AppChatSessionRepository;
import com.adityaraj.distributed_lovable.intelligence_service.service.contract.AiGenerationService;
import com.adityaraj.distributed_lovable.intelligence_service.service.contract.UsageService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class AiGenerationServiceImpl implements AiGenerationService {

    ChatClient chatClient;
    AppChatSessionRepository chatSessionRepository;
    AppChatMessageRepository appChatMessageRepository;
    AppChatEventRepository appChatEventRepository;
    UsageService usageService;
    WorkspaceClient workspaceClient;
    FileTreeContextAdvisor fileTreeContextAdvisor;
    AuthUtil authUtil;
    LlmResponseParser llmResponseParser;
//    DependencyPromptTools dependencyPromptTools;
    KafkaTemplate<String, Object> kafkaTemplate;

    @Override
    @PreAuthorize("@security.canEditProject(#projectId)")
    public Flux<StreamResponse> streamResponse(String userMessage, Long projectId) {

//        usageService.checkDailyTokensUsage();

        Long userId = authUtil.getCurrentUserId();
        AppChatSession chatSession = createAppChatSessionIfNotExists(projectId, userId);

        Map<String, Object> advisorParams = Map.of(
                "userId", userId,
                "projectId", projectId
        );

        StringBuilder fullResponseBuffer = new StringBuilder();
        CodeGenerationTools codeGenerationTools = new CodeGenerationTools(projectId, workspaceClient);

        AtomicReference<Long> startTime = new AtomicReference<>(System.currentTimeMillis());
        AtomicReference<Long> endTime = new AtomicReference<>(0L);
        AtomicReference<Usage> usageRef = new AtomicReference<>();

        return chatClient.prompt()
//                .system(SystemPrompts.getMainBasePrompt())
                .system(SystemPrompts.getTestBasePrompt())
                .user(userMessage)
//                .tools(codeGenerationTools, dependencyPromptTools)
                .tools(codeGenerationTools)
                .advisors(advisorSpec -> {
                            advisorSpec.params(advisorParams);
                            advisorSpec.advisors(fileTreeContextAdvisor);
                        }
                )
                .stream()
                .chatResponse()
                .doOnNext(response -> {
                    if (response.getResults() != null && !response.getResults().isEmpty()) {
                        String content = response.getResult().getOutput().getText();

                        if(content != null && !content.isEmpty() && endTime.get() == 0) { // first non-empty chunk received
                            endTime.set(System.currentTimeMillis());
                        }
                        if(response.getMetadata().getUsage() != null) {
                            usageRef.set(response.getMetadata().getUsage());
                        }
                        fullResponseBuffer.append(content);
                    }

                })
                .doOnComplete(() -> {
                    Schedulers.boundedElastic().schedule(() -> {
//                        parseAndSaveFiles(fullResponseBuffer.toString(), projectId);

                        long duration = (endTime.get() - startTime.get()) /  1000;
                        finalizeChats(userMessage, chatSession, fullResponseBuffer.toString(), duration, usageRef.get(), userId);
                    });
                })
                .doOnError(error -> log.error("Error during streaming for projectId: {}", projectId))
                .map(response -> {
                    if (response.getResults() != null && !response.getResults().isEmpty()) {
                        String text = response.getResult().getOutput().getText();
                        return new StreamResponse(text != null ? text : "");
                    }
                    return new StreamResponse("");
                });
    }

    private void finalizeChats(String userMessage, AppChatSession appChatSession, String fullText, Long duration, Usage usage, Long userId) {
        Long projectId = appChatSession.getId().getProjectId();

        if(usage != null) {
            int totalTokens = usage.getTotalTokens();
            usageService.recordTokenUsage(appChatSession.getId().getUserId(), totalTokens);
        }

        // Save the User message
        appChatMessageRepository.save(
                AppChatMessage.builder()
                        .appChatSession(appChatSession)
                        .role(MessageRole.USER)
                        .content(userMessage)
                        .tokensUsed(usage.getPromptTokens())
                        .build()
        );

        AppChatMessage assistantChatMessage = AppChatMessage.builder()
                .appChatSession(appChatSession)
                .role(MessageRole.ASSISTANT)
                .content("Assistant Message here...")
                .tokensUsed(usage.getCompletionTokens())
                .build();

        assistantChatMessage = appChatMessageRepository.save(assistantChatMessage);

        List<AppChatMessageAssistantEvent> chatEventList = llmResponseParser.parseAppChatEvents(fullText, assistantChatMessage);
        chatEventList.addFirst(AppChatMessageAssistantEvent.builder()
                .type(AppChatMessageAssistantEventType.THOUGHT)
                .appChatMessageAssistantEventStatus(AppChatMessageAssistantEventStatus.CONFIRMED)
                .appChatMessage(assistantChatMessage)
                .content("Thought for "+duration+"s")
                .sequenceOrder(0)
                .build());

        chatEventList.stream()
                .filter(e -> e.getType() == AppChatMessageAssistantEventType.FILE_EDIT)
                .forEach(e -> {
                    String sagaId = UUID.randomUUID().toString();
                    e.setSagaId(sagaId);
                    FileStoreRequestEvent fileStoreRequestEvent = new FileStoreRequestEvent(projectId, sagaId, e.getFilePath(), e.getContent(), userId);
                    kafkaTemplate.send("file-storage-request-event", "project-" + projectId, fileStoreRequestEvent);
                });

        appChatEventRepository.saveAll(chatEventList);
    }

    private AppChatSession createAppChatSessionIfNotExists(Long projectId, Long userId) {
        AppChatSessionId chatSessionId = new AppChatSessionId(projectId, userId);
        AppChatSession chatSession = chatSessionRepository.findById(chatSessionId).orElse(null);
        if(chatSession == null) {
            chatSession = AppChatSession.builder()
                    .id(chatSessionId)
                    .build();
            chatSession = chatSessionRepository.save(chatSession);
        }
        return chatSession;
    }
}

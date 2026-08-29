package com.adityaraj.distributed_lovable.intelligence_service.consumer;

import com.adityaraj.distributed_lovable.common_lib.enums.AppChatMessageAssistantEventStatus;
import com.adityaraj.distributed_lovable.common_lib.event.FileStoreResponseEvent;
import com.adityaraj.distributed_lovable.intelligence_service.repository.AppChatEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class IntelligenceSagaResponseHandler {

    private final AppChatEventRepository appChatEventRepository;

    @Transactional
    @KafkaListener(topics = "file-storage-response-event", groupId = "intelligence-group")
    public void handleSagaResponse(FileStoreResponseEvent response) {

        appChatEventRepository.findBySagaId(response.sagaId()).ifPresent(event -> {

            if (!AppChatMessageAssistantEventStatus.PENDING.equals(event.getAppChatMessageAssistantEventStatus())) { //Idempotency
                log.info("Response for Saga {} already handled. Skipping.", response.sagaId());
                return;
            }

            if (response.success()) {
                event.setAppChatMessageAssistantEventStatus(AppChatMessageAssistantEventStatus.CONFIRMED);
                log.info("Saga {} CONFIRMED", response.sagaId());
            } else {
                log.warn("Saga {} FAILED. Deleting event.", response.sagaId());
                event.setAppChatMessageAssistantEventStatus(AppChatMessageAssistantEventStatus.FAILED);
            }
        });
    }
}

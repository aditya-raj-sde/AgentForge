package com.adityaraj.distributed_lovable.intelligence_service.repository;

import com.adityaraj.distributed_lovable.intelligence_service.entity.AppChatMessageAssistantEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AppChatEventRepository extends JpaRepository<AppChatMessageAssistantEvent, Long> {
    Optional<AppChatMessageAssistantEvent> findBySagaId(String s);
}

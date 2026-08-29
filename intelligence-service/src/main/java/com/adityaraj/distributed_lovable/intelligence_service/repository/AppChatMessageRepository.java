package com.adityaraj.distributed_lovable.intelligence_service.repository;

import com.adityaraj.distributed_lovable.intelligence_service.entity.AppChatMessage;
import com.adityaraj.distributed_lovable.intelligence_service.entity.AppChatSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AppChatMessageRepository extends JpaRepository<AppChatMessage, Long> {

    @Query("""
            SELECT DISTINCT m FROM AppChatMessage m
            LEFT JOIN FETCH m.events e
            WHERE m.appChatSession = :chatSession
            ORDER BY m.createdAt ASC, e.sequenceOrder ASC
            """)
    List<AppChatMessage> findByChatSession(AppChatSession chatSession);
}

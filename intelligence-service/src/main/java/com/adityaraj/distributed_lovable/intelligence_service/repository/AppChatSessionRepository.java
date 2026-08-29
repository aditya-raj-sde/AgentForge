package com.adityaraj.distributed_lovable.intelligence_service.repository;

import com.adityaraj.distributed_lovable.intelligence_service.entity.AppChatSession;
import com.adityaraj.distributed_lovable.intelligence_service.entity.AppChatSessionId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppChatSessionRepository extends JpaRepository<AppChatSession, AppChatSessionId> {
}


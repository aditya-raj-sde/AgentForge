package com.adityaraj.distributed_lovable.intelligence_service.entity;

import com.adityaraj.distributed_lovable.common_lib.enums.AppChatMessageAssistantEventStatus;
import com.adityaraj.distributed_lovable.common_lib.enums.AppChatMessageAssistantEventType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "chat_events")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AppChatMessageAssistantEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    AppChatMessage appChatMessage;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    AppChatMessageAssistantEventType type;

    @Column(nullable = false)
    Integer sequenceOrder;

    @Column(columnDefinition = "text")
    String content;

    String filePath; // NULL unless FILE_EDIT

    @Column(columnDefinition = "text")
    String metadata;

    String sagaId;

    @Enumerated(EnumType.STRING)
//    @Column(nullable = false)
    AppChatMessageAssistantEventStatus appChatMessageAssistantEventStatus;

}
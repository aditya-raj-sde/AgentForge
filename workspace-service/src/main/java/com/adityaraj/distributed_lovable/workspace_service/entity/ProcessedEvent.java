package com.adityaraj.distributed_lovable.workspace_service.entity;


import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Entity
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(
        name = "processed_events",
        indexes = {} ,
        uniqueConstraints = {}
)
public class ProcessedEvent {
    @Id
    String sagaId;
    LocalDateTime processedAt;
}

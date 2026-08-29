package com.adityaraj.distributed_lovable.intelligence_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode
public class AppChatSessionId implements Serializable {

    @Column(name = "project_id")
    private Long projectId;

    @Column(name = "app_user_id")
    private Long userId;
}

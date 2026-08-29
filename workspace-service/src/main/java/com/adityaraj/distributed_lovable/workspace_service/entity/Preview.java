package com.adityaraj.distributed_lovable.workspace_service.entity;

import com.adityaraj.distributed_lovable.common_lib.enums.PreviewStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Preview {

    Long id;
    Project project;

    String namespace;
    String podName;
    String previewUrl;
    PreviewStatus previewStatus;

    Instant startedAt;
    Instant terminatedAt;

    Instant createdAt;


}

package com.adityaraj.distributed_lovable.account_service.dto.subscription;

import lombok.With;

@With
public record AppPlanLimitsResponse(
        String planName,
        Integer maxTokensPerDay,
        Integer maxProjects,
        Boolean unlimitedAi
) {
}

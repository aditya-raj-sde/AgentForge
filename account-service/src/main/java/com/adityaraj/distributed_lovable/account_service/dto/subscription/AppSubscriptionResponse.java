package com.adityaraj.distributed_lovable.account_service.dto.subscription;

import com.adityaraj.distributed_lovable.common_lib.dto.AppPlanDto;
import lombok.With;

import java.time.Instant;

@With
public record AppSubscriptionResponse(
        AppPlanDto appPlan,
        String status,
        Instant currentPeriodEnd,
        Long tokensUsedInThisCycle
) {
}

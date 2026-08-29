package com.adityaraj.distributed_lovable.account_service.dto.subscription;

import lombok.With;

@With
public record UsageTodayResponse(
        Integer tokensUsed,
        Integer tokensLimit,
        Integer previewsRunning,
        Integer previewsLimit
) {
}

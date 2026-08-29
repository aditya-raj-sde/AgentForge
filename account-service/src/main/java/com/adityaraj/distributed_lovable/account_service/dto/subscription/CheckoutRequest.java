package com.adityaraj.distributed_lovable.account_service.dto.subscription;

import lombok.With;

@With
public record CheckoutRequest(
        Long planId
) {
}

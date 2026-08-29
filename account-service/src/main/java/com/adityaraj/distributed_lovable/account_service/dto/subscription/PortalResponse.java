package com.adityaraj.distributed_lovable.account_service.dto.subscription;

import lombok.With;

@With
public record PortalResponse(
        String portalUrl
) {
}

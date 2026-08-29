package com.adityaraj.distributed_lovable.account_service.dto.auth;

public record AppUserProfileResponse(
        Long id,
        String username,
        String name
) {
}

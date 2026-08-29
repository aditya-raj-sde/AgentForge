package com.adityaraj.distributed_lovable.account_service.dto.auth;

public record AuthResponse(
        String token,
        AppUserProfileResponse user) {
}

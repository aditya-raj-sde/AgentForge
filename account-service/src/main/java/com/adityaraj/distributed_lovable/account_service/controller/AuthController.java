package com.adityaraj.distributed_lovable.account_service.controller;


import com.adityaraj.distributed_lovable.account_service.dto.auth.AuthResponse;
import com.adityaraj.distributed_lovable.account_service.dto.auth.LoginRequest;
import com.adityaraj.distributed_lovable.account_service.dto.auth.SignupRequest;
import com.adityaraj.distributed_lovable.account_service.service.contract.AuthService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
@RequestMapping("/auth")
public class AuthController {
    // =====================================================================================================================
    AuthService authService;
//    AppUserService appUserService;
    // =====================================================================================================================

    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signup(@RequestBody SignupRequest request) {
        return ResponseEntity.ok(authService.signup(request));
    }
    //-x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
    //-x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-
//    @GetMapping("/me")
//    public ResponseEntity<AppUserProfileResponse> getProfile() {
//        Long userId = 1L;
//        return ResponseEntity.ok(appUserService.getProfile(userId));
//    } TODO

    // =====================================================================================================================
}
package com.adityaraj.distributed_lovable.account_service.controller;

import com.adityaraj.distributed_lovable.account_service.mapper.AppUserMapper;
import com.adityaraj.distributed_lovable.account_service.repository.AppUserRepository;
import com.adityaraj.distributed_lovable.account_service.service.contract.AppSubscriptionService;
import com.adityaraj.distributed_lovable.common_lib.dto.AppPlanDto;
import com.adityaraj.distributed_lovable.common_lib.dto.AppUserDto;
import com.adityaraj.distributed_lovable.common_lib.error.AppResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/internal/v1")
@RequiredArgsConstructor
public class InternalAccountController {

    private final AppUserRepository appUserRepository;
    private final AppUserMapper appUserMaper;
    private final AppSubscriptionService appSubscriptionService;

    @GetMapping("/users/{id}")
    public AppUserDto getUserById(@PathVariable Long id) {
        return appUserRepository.findById(id)
                .map(appUserMaper::toAppUserDto)
                .orElseThrow(() -> new AppResourceNotFoundException("User", id));
    }

    @GetMapping("/users/by-email")
    public Optional<AppUserDto> getUserByEmail(@RequestParam String email) {
        return appUserRepository.findByUsernameIgnoreCase(email)
                .map(appUserMaper::toAppUserDto);
    }

    @GetMapping("/billing/current-plan")
    public AppPlanDto getCurrentSubscribedPlan() {
        return appSubscriptionService.getCurrentSubscribedPlanByUser();
    }
}

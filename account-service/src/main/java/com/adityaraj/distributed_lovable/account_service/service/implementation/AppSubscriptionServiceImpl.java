package com.adityaraj.distributed_lovable.account_service.service.implementation;

import com.adityaraj.distributed_lovable.account_service.dto.subscription.AppSubscriptionResponse;
import com.adityaraj.distributed_lovable.account_service.entity.AppPlan;
import com.adityaraj.distributed_lovable.account_service.entity.AppSubscription;
import com.adityaraj.distributed_lovable.account_service.entity.AppUser;
import com.adityaraj.distributed_lovable.account_service.mapper.AppSubscriptionMapper;
import com.adityaraj.distributed_lovable.account_service.repository.AppPlanRepository;
import com.adityaraj.distributed_lovable.account_service.repository.AppSubscriptionRepository;
import com.adityaraj.distributed_lovable.account_service.repository.AppUserRepository;
import com.adityaraj.distributed_lovable.account_service.service.contract.AppSubscriptionService;
import com.adityaraj.distributed_lovable.common_lib.dto.AppPlanDto;
import com.adityaraj.distributed_lovable.common_lib.enums.AppSubscriptionStatus;
import com.adityaraj.distributed_lovable.common_lib.error.AppResourceNotFoundException;
import com.adityaraj.distributed_lovable.common_lib.security.AuthUtil;
import jakarta.transaction.Transactional;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Set;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class AppSubscriptionServiceImpl implements AppSubscriptionService {
    // =====================================================================================================================
    AppSubscriptionRepository appSubscriptionRepository;
    AppSubscriptionMapper appSubscriptionMapper;
    AppUserRepository appUserRepository;
    AppPlanRepository appPlanRepository;
    AuthUtil authUtil;
//    @NonFinal Integer FREE_TIER_PROJECTS_ALLOWED = 100;
    // =====================================================================================================================

    @Override
    public AppSubscriptionResponse getCurrentSubscription() {
        Long userId = authUtil.getCurrentUserId();

        var currentSubscription = appSubscriptionRepository.findByAppUserIdAndStatusIn(userId, Set.of(
                AppSubscriptionStatus.ACTIVE, AppSubscriptionStatus.PAST_DUE,
                AppSubscriptionStatus.TRIALING
        )).orElse(new AppSubscription());
        return appSubscriptionMapper.toAppSubscriptionResponse(currentSubscription);
    }
    //-x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-
    @Override
    public void activateSubscription(Long userId, Long planId, String subscriptionId, String gatewayCustomerId) {
        log.info("Activating......");
        if (appSubscriptionRepository.existsByGatewaySubscriptionId(subscriptionId)) return;

        AppUser appUser = getAppUser(userId);
        AppPlan appPlan = getAppPlan(planId);

        AppSubscription appSubscription = AppSubscription.builder()
                .appUser(appUser)
                .appPlan(appPlan)
                .gatewaySubscriptionId(subscriptionId)
                .status(AppSubscriptionStatus.INCOMPLETE)
                .build();

        appSubscriptionRepository.save(appSubscription);
    }
    //-x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-
    @Override
    @Transactional
    public void updateSubscription(String gatewaySubscriptionId, AppSubscriptionStatus status, Instant periodStart,
                                   Instant periodEnd, Boolean cancelAtPeriodEnd, Long planId) {
        AppSubscription appSubscription = getSubscription(gatewaySubscriptionId);
        boolean hasSubscriptionUpdated = false;

        if(status != null && status != appSubscription.getStatus()) {
            appSubscription.setStatus(status);
            hasSubscriptionUpdated = true;
        }
        if(periodStart != null && !periodStart.equals(appSubscription.getCurrentPeriodStart())) {
            appSubscription.setCurrentPeriodStart(periodStart);
            hasSubscriptionUpdated = true;
        }
        if(periodEnd != null && !periodEnd.equals(appSubscription.getCurrentPeriodEnd())) {
            appSubscription.setCurrentPeriodEnd(periodEnd);
            hasSubscriptionUpdated = true;
        }
        if(cancelAtPeriodEnd != null && cancelAtPeriodEnd != appSubscription.getCancelAtPeriodEnd()) {
            appSubscription.setCancelAtPeriodEnd(cancelAtPeriodEnd);
            hasSubscriptionUpdated = true;
        }
        if(planId != null && !planId.equals(appSubscription.getAppPlan().getId())) {
            AppPlan newAppPlan = getAppPlan(planId);
            appSubscription.setAppPlan(newAppPlan);
            hasSubscriptionUpdated = true;
        }
        if(hasSubscriptionUpdated) {
            log.debug("AppSubscription has been updated: {}", gatewaySubscriptionId);
            appSubscriptionRepository.save(appSubscription);
        }
    }
    //-x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-
    @Override
    public void cancelSubscription(String gatewaySubscriptionId) {
        AppSubscription appSubscription = getSubscription(gatewaySubscriptionId);
        appSubscription.setStatus(AppSubscriptionStatus.CANCELED);
        appSubscriptionRepository.save(appSubscription);
    }
    //-x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-
    @Override
    public void renewSubscriptionPeriod(String gatewaySubscriptionId, Instant periodStart, Instant periodEnd) {
        AppSubscription appSubscription = getSubscription(gatewaySubscriptionId);
        Instant newStart = periodStart != null ? periodStart : appSubscription.getCurrentPeriodEnd();
        appSubscription.setCurrentPeriodStart(newStart);
        appSubscription.setCurrentPeriodEnd(periodEnd);
        if(appSubscription.getStatus() == AppSubscriptionStatus.PAST_DUE || appSubscription.getStatus() == AppSubscriptionStatus.INCOMPLETE) {
            appSubscription.setStatus(AppSubscriptionStatus.ACTIVE);
        }
        appSubscriptionRepository.save(appSubscription);
    }
    //-x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-
    @Override
    public void markSubscriptionPastDue(String gatewaySubscriptionId) {
        AppSubscription appSubscription = getSubscription(gatewaySubscriptionId);
        if(appSubscription.getStatus() == AppSubscriptionStatus.PAST_DUE) {
            log.debug("AppSubscription is already past due, gatewaySubscriptionId: {}", gatewaySubscriptionId);
            return;
        }
        appSubscription.setStatus(AppSubscriptionStatus.PAST_DUE);
        appSubscriptionRepository.save(appSubscription);

        // Notify user via email..
    }

    @Override
    public AppPlanDto getCurrentSubscribedPlanByUser() {
        AppSubscriptionResponse subscription = getCurrentSubscription();
        return subscription.appPlan();
    }

    /*-x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-
    -x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-*/
    //Internal methods
    private AppUser getAppUser(Long userId) {
        return appUserRepository.findById(userId)
                .orElseThrow(() -> new AppResourceNotFoundException("User", userId));
    }
    //-x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-
    private AppPlan getAppPlan(Long planId) {
        return appPlanRepository.findById(planId)
                .orElseThrow(() -> new AppResourceNotFoundException("AppPlan", planId));

    }
    //-x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-
    private AppSubscription getSubscription(String gatewaySubscriptionId) {
        return appSubscriptionRepository.findByGatewaySubscriptionId(gatewaySubscriptionId).orElseThrow(() ->
                new AppResourceNotFoundException("AppSubscription", "gatewaySubscriptionId", gatewaySubscriptionId));
    }

    // =====================================================================================================================
}


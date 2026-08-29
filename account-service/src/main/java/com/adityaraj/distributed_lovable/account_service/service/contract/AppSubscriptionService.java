package com.adityaraj.distributed_lovable.account_service.service.contract;

import com.adityaraj.distributed_lovable.account_service.dto.subscription.AppSubscriptionResponse;
import com.adityaraj.distributed_lovable.common_lib.dto.AppPlanDto;
import com.adityaraj.distributed_lovable.common_lib.enums.AppSubscriptionStatus;

import java.time.Instant;

public interface AppSubscriptionService {
    AppSubscriptionResponse getCurrentSubscription();
    void activateSubscription(Long userId, Long planId, String subscriptionId, String gatewayCustomerId);
    void updateSubscription(String id, AppSubscriptionStatus status, Instant periodStart, Instant periodEnd, Boolean cancelAtPeriodEnd, Long planId);
    void cancelSubscription(String id);
    void renewSubscriptionPeriod(String subId, Instant periodStart, Instant periodEnd);
    void markSubscriptionPastDue(String subId);
    AppPlanDto getCurrentSubscribedPlanByUser();
}

package com.adityaraj.distributed_lovable.account_service.repository;

import com.adityaraj.distributed_lovable.account_service.entity.AppSubscription;
import com.adityaraj.distributed_lovable.common_lib.enums.AppSubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.Set;

public interface AppSubscriptionRepository extends JpaRepository<AppSubscription, Long> {
    Optional<AppSubscription> findByAppUserIdAndStatusIn(Long userId, Set<AppSubscriptionStatus> active);
    boolean existsByGatewaySubscriptionId(String subscriptionId);
    Optional<AppSubscription> findByGatewaySubscriptionId(String gatewaySubscriptionId);
}

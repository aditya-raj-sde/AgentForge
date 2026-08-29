package com.adityaraj.distributed_lovable.account_service.repository;

import com.adityaraj.distributed_lovable.account_service.entity.AppPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AppPlanRepository extends JpaRepository<AppPlan, Long> {
    Optional<AppPlan> findByGatewayPriceId(String id);
}
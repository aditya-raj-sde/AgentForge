package com.adityaraj.distributed_lovable.account_service.mapper;

import com.adityaraj.distributed_lovable.account_service.dto.subscription.AppSubscriptionResponse;
import com.adityaraj.distributed_lovable.account_service.entity.AppPlan;
import com.adityaraj.distributed_lovable.account_service.entity.AppSubscription;
import com.adityaraj.distributed_lovable.common_lib.dto.AppPlanDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AppSubscriptionMapper {

    AppSubscriptionResponse toAppSubscriptionResponse(AppSubscription appSubscription);
    AppPlanDto toAppPlanResponse(AppPlan appPlan);
}

package com.adityaraj.distributed_lovable.common_lib.dto;

public record AppPlanDto(
        Long id,
        String name,
        Integer maxProjects,
        Integer maxTokensPerDay,
        Boolean unlimitedAi,
        String price
) {
}

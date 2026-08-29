package com.adityaraj.distributed_lovable.intelligence_service.service.contract;


public interface UsageService {
    void recordTokenUsage(Long userId, int actualTokens);
    void checkDailyTokensUsage();
}

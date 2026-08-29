package com.adityaraj.distributed_lovable.workspace_service.service.contract;


import com.adityaraj.distributed_lovable.workspace_service.dto.deploy.DeployResponse;

public interface DeploymentService {
    DeployResponse deploy(Long projectId) throws InterruptedException;

    String getDeployStatus(Long projectId);
}

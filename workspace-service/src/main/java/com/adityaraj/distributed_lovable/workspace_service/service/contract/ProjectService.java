package com.adityaraj.distributed_lovable.workspace_service.service.contract;


import com.adityaraj.distributed_lovable.common_lib.enums.ProjectPermission;
import com.adityaraj.distributed_lovable.workspace_service.dto.project.ProjectRequest;
import com.adityaraj.distributed_lovable.workspace_service.dto.project.ProjectResponse;
import com.adityaraj.distributed_lovable.workspace_service.dto.project.ProjectSummaryResponse;

import java.util.List;

public interface ProjectService {
    List<ProjectSummaryResponse> getUserProjects();
    ProjectSummaryResponse getUserProjectById(Long id);
    ProjectResponse createProject(ProjectRequest request);
    ProjectResponse updateProject(Long id, ProjectRequest request);
    void softDelete(Long id);
    boolean hasPermission(Long projectId, ProjectPermission permission);
}



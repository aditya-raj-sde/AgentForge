package com.adityaraj.distributed_lovable.workspace_service.controller;


import com.adityaraj.distributed_lovable.common_lib.dto.ProjectFileTreeDto;
import com.adityaraj.distributed_lovable.common_lib.enums.ProjectPermission;
import com.adityaraj.distributed_lovable.workspace_service.service.contract.ProjectFileService;
import com.adityaraj.distributed_lovable.workspace_service.service.contract.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RequestMapping("/internal/v1/")
@RestController
public class InternalWorkspaceController {

    private final ProjectService projectService;
    private final ProjectFileService projectFileService;

    @GetMapping("/projects/{projectId}/files/tree")
    public ProjectFileTreeDto getFileTree(@PathVariable Long projectId) {
        return projectFileService.getProjectFileTree(projectId);
    }

    @GetMapping("/projects/{projectId}/files/content")
    public String getFileContent(@PathVariable Long projectId, @RequestParam String path) {
        return projectFileService.getProjectFileContent(projectId, path);
    }

    @GetMapping("/projects/{projectId}/permissions/check")
    public boolean checkProjectPermission(
            @PathVariable Long projectId,
            @RequestParam ProjectPermission permission) {
        return projectService.hasPermission(projectId, permission);
    }
}


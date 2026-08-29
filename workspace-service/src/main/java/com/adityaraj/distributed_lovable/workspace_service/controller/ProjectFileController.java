package com.adityaraj.distributed_lovable.workspace_service.controller;

import com.adityaraj.distributed_lovable.common_lib.dto.ProjectFileTreeDto;
import com.adityaraj.distributed_lovable.workspace_service.dto.project.ProjectFileContentResponse;
import com.adityaraj.distributed_lovable.workspace_service.service.contract.ProjectFileService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
@RequestMapping("/projects/{projectId}/files")
public class ProjectFileController {

    private final ProjectFileService projectFileService;

    @GetMapping
    public ResponseEntity<ProjectFileTreeDto> getFileTree(@PathVariable Long projectId) {
        return ResponseEntity.ok(projectFileService.getProjectFileTree(projectId));
    }

    @GetMapping("/content")
    public ResponseEntity<String> getFile(
            @PathVariable Long projectId,
            @RequestParam String path) {
        return ResponseEntity.ok(projectFileService.getProjectFileContent(projectId, path));
    }

}

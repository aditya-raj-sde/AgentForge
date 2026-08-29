package com.adityaraj.distributed_lovable.workspace_service.service.contract;


import com.adityaraj.distributed_lovable.common_lib.dto.ProjectFileTreeDto;
import com.adityaraj.distributed_lovable.workspace_service.dto.project.ProjectFileContentResponse;

public interface ProjectFileService {
    ProjectFileTreeDto getProjectFileTree(Long projectId);
    String getProjectFileContent(Long projectId, String path);
    void saveFile(Long projectId, String filePath, String fileContent);
}


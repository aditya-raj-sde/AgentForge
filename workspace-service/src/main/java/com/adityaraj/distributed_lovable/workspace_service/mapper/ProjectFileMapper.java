package com.adityaraj.distributed_lovable.workspace_service.mapper;


import com.adityaraj.distributed_lovable.common_lib.dto.ProjectFileNode;
import com.adityaraj.distributed_lovable.workspace_service.entity.ProjectFile;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProjectFileMapper {

    List<ProjectFileNode> toListOfFileNode(List<ProjectFile> projectFileList);
}

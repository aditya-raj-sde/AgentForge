package com.adityaraj.distributed_lovable.workspace_service.service.implementation;

import com.adityaraj.distributed_lovable.common_lib.dto.ProjectFileNode;
import com.adityaraj.distributed_lovable.common_lib.dto.ProjectFileTreeDto;
import com.adityaraj.distributed_lovable.common_lib.error.AppResourceNotFoundException;
import com.adityaraj.distributed_lovable.workspace_service.entity.Project;
import com.adityaraj.distributed_lovable.workspace_service.entity.ProjectFile;
import com.adityaraj.distributed_lovable.workspace_service.mapper.ProjectFileMapper;
import com.adityaraj.distributed_lovable.workspace_service.repository.ProjectFileRepository;
import com.adityaraj.distributed_lovable.workspace_service.repository.ProjectRepository;
import com.adityaraj.distributed_lovable.workspace_service.service.contract.ProjectFileService;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ProjectFileServiceImpl implements ProjectFileService {
    ProjectRepository projectRepository;
    ProjectFileRepository projectFileRepository;
    MinioClient minioClient;
    ProjectFileMapper projectFileMapper;

    @Value("${minio.project-bucket}")
    @NonFinal String projectBucket;

    private static final String BUCKET_NAME = "projects";


    @Override
    public ProjectFileTreeDto getProjectFileTree(Long projectId) {
        List<ProjectFile> projectFileList = projectFileRepository.findByProjectId(projectId);
        List<ProjectFileNode> projectProjectFileNodes = projectFileMapper.toListOfFileNode(projectFileList);
        return new ProjectFileTreeDto(projectProjectFileNodes);
    }

    @Override
    public String getProjectFileContent(Long projectId, String path) {
        String objectName = projectId + "/" + path;
        try (
                InputStream inputStream = minioClient.getObject(
                        GetObjectArgs.builder()
                                .bucket(BUCKET_NAME)
                                .object(objectName)
                                .build())) {

            //
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("Failed to read file: {}/{}", projectId, path, e);
            throw new RuntimeException("Failed to read file content", e);
        }
    }

    @Override
    @Transactional
    public void saveFile(Long projectId, String path, String content) {
        Project project = projectRepository.findById(projectId).orElseThrow(
                () -> new AppResourceNotFoundException("Project", projectId)
        );

        String cleanPath = path.startsWith("/") ? path.substring(1) : path;
        String objectKey = projectId + "/" + cleanPath;

        try {
            byte[] contentBytes = content.getBytes(StandardCharsets.UTF_8);
            InputStream inputStream = new ByteArrayInputStream(contentBytes);
            // saving the file content
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(projectBucket)
                            .object(objectKey)
                            .stream(inputStream, contentBytes.length, -1)
                            .contentType(determineContentType(path))
                            .build());

            // Saving the metaData
            ProjectFile file = projectFileRepository.findByProjectIdAndPath(projectId, cleanPath)
                    .orElseGet(() -> ProjectFile.builder()
                            .project(project)
                            .path(cleanPath)
                            .minioObjectKey(objectKey)
                            .createdAt(Instant.now())
                            .build());

            file.setUpdatedAt(Instant.now());
            projectFileRepository.save(file);
            log.info("Saved file: {}", objectKey);
        } catch (Exception e) {
            log.error("Failed to save file {}/{}", projectId, cleanPath, e);
            throw new RuntimeException("File save failed", e);
        }

    }

    private String determineContentType(String path) {
        String type = URLConnection.guessContentTypeFromName(path);
        if (type != null) return type;
        if (path.endsWith(".jsx") || path.endsWith(".ts") || path.endsWith(".tsx")) return "text/javascript";
        if (path.endsWith(".json")) return "application/json";
        if (path.endsWith(".css")) return "text/css";
        return "text/plain";
    }
}


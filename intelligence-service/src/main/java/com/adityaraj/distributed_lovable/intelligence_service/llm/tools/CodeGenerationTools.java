package com.adityaraj.distributed_lovable.intelligence_service.llm.tools;

import com.adityaraj.distributed_lovable.intelligence_service.client.WorkspaceClient;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CodeGenerationTools {

    Long projectId;
    WorkspaceClient workspaceClient;

    @Tool(name = "read_files",
            description = "Read the content of files. Only input the relative file paths present inside the FILE_TREE. Always include the full relative path (e.g. src/App.tsx, not just App.tsx). DO NOT input any path which is not present under the FILE_TREE.")
    public List<String> readFiles(
            @ToolParam(description = "List of relative paths (e.g., ['src/App.tsx'])")
            List<String> paths
    ) {

        List<String> result = new ArrayList<>();

        for(String path: paths) {
            String cleanPath = path.startsWith("/") ? path.substring(1) : path;

            log.info("Requested file: {}", cleanPath);

            String content = workspaceClient.getProjectFileContent(projectId, cleanPath);

            result.add(String.format(
                    "--- START OF FILE: %s ---\n%s\n--- END OF FILE ---",
                    cleanPath, content
            ));

        }

        return result;
    }
}

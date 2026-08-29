package com.adityaraj.distributed_lovable.intelligence_service.llm.tools;


import com.adityaraj.distributed_lovable.intelligence_service.llm.PromptUtils.DependencyPromptRegistry;
import com.adityaraj.distributed_lovable.intelligence_service.llm.PromptUtils.DependencyType;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DependencyPromptTools {

    DependencyPromptRegistry registry;

    @Tool(description = """
        Returns list of all dependencies that have available guidelines.
        Call ONCE per response only if unsure what dependencies have guidelines.
        Do NOT call if you already know what dependencies are needed.
        """)
    public List<String> getAvailableDependencies() {
        return registry.getAvailableTypes();
    }

    @Tool(description = """
        Fetches base guidelines for one or more dependencies before writing code.
        ALWAYS batch ALL needed dependencies into ONE single call.
        Never make separate calls per dependency.
        Only call for dependencies you are about to use in this response.
        """)
    public String getBaseDependencyGuidelines(
            @ToolParam(description = """
                List of dependency types to fetch base guidelines for.
                Batch ALL dependencies you need into this single call.
                Example: [REACT_WITH_TYPESCRIPT, TAILWIND_CSS, ZUSTAND]
                """)
            List<DependencyType> dependencies
    ) {
        return dependencies.stream()
                .map(registry::getBasePrompt)
                .collect(Collectors.joining("\n\n---\n\n"));
    }

    @Tool(description = """
        Lists all available named guideline topics for a specific dependency.
        Call this when base guidelines are insufficient and you want to check
        if specific guidance exists for a particular problem.
        Never call this preemptively — only when you actually face a specific issue.
        """)
    public List<String> getAvailableGuidelinesByDependency(
            @ToolParam(description = """
                The dependency type to list available named guideline topics for.
                Example: REACT_WITH_TYPESCRIPT, TAILWIND_CSS, FRAMER_MOTION, ZUSTAND
                """)
            DependencyType type
    ) {
        return registry.getPromptNamesByType(type);
    }

    @Tool(description = """
        Fetches a specific named guideline for a dependency.
        Always call getAvailableGuidelinesByDependency first to confirm the prompt exists.
        Only call when base guidelines are not enough for the current problem.
        Never fetch specific guidelines as a precaution.
        """)
    public String getSpecificDependencyGuideline(
            @ToolParam(description = """
                The dependency type to fetch a specific guideline for.
                Example: TAILWIND_CSS, FRAMER_MOTION, ZUSTAND
                """)
            DependencyType type,

            @ToolParam(description = """
                The exact name of the named guideline to fetch.
                Must match one of the names returned by getAvailableGuidelinesByDependency.
                Never guess this value — always confirm it exists first.
                Example: TAILWIND_CSS_ANIMATIONS, FRAMER_MOTION_PAGE_TRANSITIONS
                """)
            String promptName
    ) {
        return registry.getPromptByDependencyTypeAndName(type, promptName)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No prompt named '" + promptName + "' for dependency: " + type));
    }
}
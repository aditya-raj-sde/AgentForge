package com.adityaraj.distributed_lovable.intelligence_service.llm.PromptUtils;

import com.adityaraj.distributed_lovable.intelligence_service.llm.PromptUtils.prompts.dependencyPrompts.*;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class DependencyPromptRegistry {

    private final Map<DependencyType, DependencyPrompt> registry = new EnumMap<>(DependencyType.class);

    @PostConstruct
    public void init() {
        register(DependencyType.REACT_WITH_TYPESCRIPT,
                new BasePrompt("REACT_WITH_TYPESCRIPT_BASE", ReactWithTypeScriptPrompts.BASE_PROMPT)
        );

        register(DependencyType.TAILWIND_CSS,
                new BasePrompt("TAILWIND_CSS_BASE", TailwindCSSPrompts.BASE_PROMPT)
        );

        register(DependencyType.DAISY_UI,
                new BasePrompt("DAISY_UI_BASE", DaisyUIPrompts.BASE_PROMPT)
        );

        register(DependencyType.FRAMER_MOTION,
                new BasePrompt("FRAMER_MOTION_BASE", FramerMotionPrompts.BASE_PROMPT)
        );

        register(DependencyType.REACT_ROUTER_DOM,
                new BasePrompt("REACT_ROUTER_DOM_BASE", ReacterRouterDomPrompts.BASE_PROMPT)
        );

        register(DependencyType.REACT_DROPZONE,
                new BasePrompt("REACT_DROPZONE_BASE", ReactDropZonePrompts.BASE_PROMPT)
        );

        register(DependencyType.ZUSTAND,
                new BasePrompt("ZUSTAND_BASE", ZustandPrompts.BASE_PROMPT)
        );

        register(DependencyType.AXIOS,
                new BasePrompt("AXIOS_BASE", AxiosPrompts.BASE_PROMPT)
        );

        register(DependencyType.REACT_HOOK_FORM_AND_ZOD,
                new BasePrompt("REACT_HOOK_FORM_AND_ZOD_BASE", ReactHookFormAndZodPrompts.BASE_PROMPT)
        );

        register(DependencyType.TANSTACK_QUERY,
                new BasePrompt("TANSTACK_QUERY_BASE", TanStackQueryPrompts.BASE_PROMPT)
        );

        register(DependencyType.TANSTACK_TABLE,
                new BasePrompt("TANSTACK_TABLE_BASE", TanStackTablePrompts.BASE_PROMPT)
        );

        register(DependencyType.SONNER,
                new BasePrompt("SONNER_BASE", SonnerPrompts.BASE_PROMPT)
        );

        register(DependencyType.RECHARTS,
                new BasePrompt("RECHARTS_BASE", ReChartsPrompts.BASE_PROMPT)
        );

        register(DependencyType.DATE_FNS,
                new BasePrompt("DATE_FNS_BASE", DateFNSPrompts.BASE_PROMPT)
        );

        register(DependencyType.DND_KIT,
                new BasePrompt("DND_KIT_BASE", DndKitPrompts.BASE_PROMPT)
        );

        register(DependencyType.CN_UTILITY,
                new BasePrompt("CN_BASE", CNPrompts.BASE_PROMPT)
        );
    }

    private void register(DependencyType type, BasePrompt basePrompt, NamedPrompt... additional) {
        Map<String, NamedPrompt> additionalMap = Arrays.stream(additional)
                .collect(Collectors.toMap(NamedPrompt::name, p -> p));
        registry.put(type, new DependencyPrompt(type, basePrompt, additionalMap));
    }

    public String getBasePrompt(DependencyType type) {
        DependencyPrompt prompt = registry.get(type);
        if (prompt == null) throw new IllegalArgumentException("No prompt registered for: " + type);
        return prompt.getBasePrompt();
    }

    public List<String> getPromptNamesByType(DependencyType type) {
        DependencyPrompt prompt = registry.get(type);
        if (prompt == null) throw new IllegalArgumentException("No prompt registered for: " + type);
        return prompt.getAdditionalPromptNames();
    }

    public Optional<String> getPromptByDependencyTypeAndName(DependencyType type, String promptName) {
        return Optional.ofNullable(registry.get(type))
                .flatMap(p -> p.getPromptByName(promptName));
    }

    public List<String> getAvailableTypes() {
        return registry.keySet().stream()
                .map(Enum::name)
                .toList();
    }
}
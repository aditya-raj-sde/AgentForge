package com.adityaraj.distributed_lovable.intelligence_service.llm.PromptUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public record DependencyPrompt(
        DependencyType type,
        BasePrompt basePrompt,
        Map<String, NamedPrompt> additionalPrompts
) {
    public String getBasePrompt() {
        return basePrompt.content();
    }

    public List<String> getAdditionalPromptNames() {
        return new ArrayList<>(additionalPrompts.keySet());
    }

    public Optional<String> getPromptByName(String name) {
        return Optional.ofNullable(additionalPrompts.get(name))
                .map(NamedPrompt::content);
    }
}
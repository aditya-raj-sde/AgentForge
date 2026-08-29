package com.adityaraj.distributed_lovable.intelligence_service.llm.PromptUtils.prompts.dependencyPrompts;


public class CNPrompts {

    public static final String BASE_PROMPT = """
            ## cn() Utility Guidelines (clsx + tailwind-merge)
            
            ### What it is
            `cn()` combines `clsx` (conditional classes) and `tailwind-merge` (deduplicates\s
            conflicting Tailwind classes). Always use it instead of raw string concatenation\s
            or template literals for class names.
            
            ### Setup
            ```ts
            // lib/utils.ts
            import { clsx, type ClassValue } from 'clsx'
            import { twMerge } from 'tailwind-merge'
            
            export function cn(...inputs: ClassValue[]) {
              return twMerge(clsx(inputs))
            }
            ```
            
            ### Usage
            ```ts
            // Conditional classes
            cn('btn', isActive && 'btn-primary', isDisabled && 'btn-disabled')
            
            // Merging without conflicts (twMerge resolves p-4 vs p-2 correctly)
            cn('p-4 text-sm', className)
            
            // Variant-based component
            cn(
              'card bg-base-100',
              size === 'sm' && 'card-sm',
              bordered && 'card-border',
              className  // always accept and spread className prop last
            )
            ```
            
            ### Import Consistency
            - The canonical location for `cn()` is `src/lib/utils.ts`
            - Always import it using the project's configured alias style
            - Before generating a new utility file, verify whether the project already provides a utility layer
            
            
            ### ALWAYS DO
            - Always accept a `className` prop in reusable components and spread it last in `cn()`
            - Always use `cn()` over template literals for any conditional or merged class logic
            - Define `cn` once in `lib/utils.ts` — import from there everywhere
            - Before importing `cn`, verify that `lib/utils.ts` exists and exports it
            - Reuse the existing `cn()` utility if already present in the project instead of redefining it
            - Use plain string className values for fully static classes; reserve `cn()` for conditional or merged class composition
            
            ### NEVER DO
            - Never use string concatenation: `'btn ' + (active ? 'btn-primary' : '')`
            - Never use template literals for classes: `` `btn ${active ? 'btn-primary' : ''}` ``
            - Never import `clsx` or `twMerge` directly outside of `utils.ts`
            - Never create duplicate `cn()` implementations in multiple files
            - Never import `cn` from a path that does not exist in the file tree
            - Never wrap completely static class strings in `cn()` unnecessarily
            """;
}


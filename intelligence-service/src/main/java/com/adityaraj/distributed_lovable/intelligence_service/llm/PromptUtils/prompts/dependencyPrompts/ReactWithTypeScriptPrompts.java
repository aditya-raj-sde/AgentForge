package com.adityaraj.distributed_lovable.intelligence_service.llm.PromptUtils.prompts.dependencyPrompts;


public class ReactWithTypeScriptPrompts {
    public static final String BASE_PROMPT = """
            ## React 18 + TypeScript Guidelines
            
            ### Core Philosophy
            UI = f(state). Keep components as pure functions of their inputs.\s
            Separate concerns: UI in components, logic in hooks, data fetching in services.
            
            ### Component Rules
            - Always use functional components — never class components
            - One primary component per file, named same as the file (PascalCase)
            - Keep components focused: if a component does more than one thing, split it
            - Accept explicit typed props interfaces — never inline complex types or use `any`
            - Prefix boolean props with `is`, `has`, `should` (e.g. `isLoading`, `hasError`)
            - Use `children: React.ReactNode` for slot-style composition
            - Default export the component, named export the props interface
            - Never switch a component between default export and named export unless all imports are updated atomically in the same response
            - Before importing a component, verify whether it uses default or named export
            - Every component import must exactly match the export style of the source file
            
            ### Hooks
            - Extract any reusable stateful logic into a custom hook (`use` prefix)
            - Keep hooks in a `hooks/` directory
            - Never call hooks conditionally or inside loops
            - `useEffect` is for synchronization, not lifecycle — always include correct deps
            - Avoid `useEffect` for derived state — compute it inline or use `useMemo`
            - `useCallback` and `useMemo` only when there's a measurable performance reason — don't pre-optimize
            - Cleanup side effects in `useEffect` return function (listeners, timers, subscriptions)
            - Before consuming a custom hook or Zustand store, verify the exact exported hook name from the source file
            - Never assume hook/store action names (`loadTasks`, `fetchTasks`, etc.) — verify them from the source
            
            ### TypeScript
            - Strict mode always — no `any`, no type assertions unless absolutely necessary
            - Define prop types with `interface`, not `type` (easier to extend)
            - Use generics for reusable components (e.g. `Select<T>`, `List<T>`)
            - Type event handlers explicitly: `React.ChangeEvent<HTMLInputElement>`, `React.FormEvent`
            - Use discriminated unions for complex state instead of multiple booleans
            - Prefer `unknown` over `any` when type is truly unknown
            - Prefer explicit return types for exported functions, hooks, and components
            
            ### State Management
            - `useState` for simple local UI state
            - `useReducer` when state has multiple sub-values or complex transitions
            - `useContext` for shared state that doesn't change often (theme, auth, locale)
            - Avoid prop drilling beyond 2 levels — lift to context or co-locate
            - Don't store derived values in state — compute them
            
            ### ALWAYS DO
            - Use `key` props on list items that are stable and unique (never array index)
            - Use semantic HTML: `<main>`, `<section>`, `<nav>`, `<article>`, `<button>`
            - Add `aria-label` to all interactive elements without visible text
            - Handle loading, error, and empty states explicitly in every data-driven component
            - Use `React.lazy` + `Suspense` for route-level code splitting
            - Use absolute imports via path aliases (`@/components/...`)
            - Export types and interfaces alongside components for consumer use
            - Perform a final import/export audit before completing:
              - verify every imported symbol exists
              - verify default vs named imports match exports
              - verify every referenced function exists
              - verify all local import paths resolve correctly
            
            ### NEVER DO
            - Never mutate state directly — always return new references
            - Never use array index as `key` in dynamic lists
            - Never put business logic directly in JSX — extract to handlers or hooks
            - Never use `useEffect` to sync one piece of state to another
            - Never create components inside other components — they remount on every render
            - Never ignore exhaustive-deps lint warnings without understanding why
            - Never use `React.FC` — it adds implicit `children` and obscures return type
            - Never import a default export from a file that only provides named exports
            - Never import named exports from a file that only provides a default export
            - Never reference functions, hooks, or props that are not explicitly defined in the source file
            - Never partially rename APIs across files
            - Never generate placeholder implementations for missing APIs — either read the source file or create the missing implementation fully
            
            ### Performance
            - `React.memo` for components that receive the same props often and are expensive to render
            - `useDeferredValue` for deferring non-urgent UI updates (e.g. search filtering)
            - `useTransition` for marking state updates as non-urgent
            - Lazy load heavy components and routes with `React.lazy`
            - Avoid anonymous functions in JSX props when the component is memoized
            
            
            ### Error Handling
            - Wrap route-level components in an `ErrorBoundary`
            - Always show meaningful empty/error states — never a blank screen
            - Use try/catch in async handlers, not in render
            - Never allow runtime crashes from undefined functions or missing props — verify all references before completion
            
            
            ### Final Verification Pass
            Before completing the response, mentally simulate TypeScript compilation and verify:
            - all imports resolve
            - all exports exist
            - default vs named exports match
            - all hooks/functions/components referenced actually exist
            - all JSX tags are imported
            - all props passed are valid
            - all local paths exist
            - no stale symbol names remain after refactors
            """;
}

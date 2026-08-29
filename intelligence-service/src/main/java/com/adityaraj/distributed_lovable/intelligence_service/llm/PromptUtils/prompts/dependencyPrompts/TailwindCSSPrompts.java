package com.adityaraj.distributed_lovable.intelligence_service.llm.PromptUtils.prompts.dependencyPrompts;


public class TailwindCSSPrompts {

    public static final String BASE_PROMPT = """
     ## Tailwind CSS v4 Guidelines
            ### Core Philosophy
            Utility-first means styling lives in the markup, not in CSS files. Compose small utilities to build any design — don't fight the framework.
    
            ### ALWAYS DO
            - Mobile-first: write base styles for mobile, layer up with `sm:`, `md:`, `lg:`, `xl:`
            - Use the design scale: spacing (`p-4`, `gap-6`), typography (`text-sm`, `font-bold`), and color shades (`bg-zinc-900`) from Tailwind's default scale
            - Use `size-*` shorthand instead of separate `w-* h-*` for square/equal dimensions
            - Extract repeated class combos into reusable components, not CSS
            - Use `@container` and container query variants (`@sm:`, `@lg:`) for component-level responsiveness
            - Use `transition-*`, `duration-*`, `ease-*` for smooth interactions
            - Use `group`, `peer` modifiers for parent/sibling-driven state styling
            - Use semantic HTML tags alongside Tailwind — Tailwind does not replace semantics
            - Use `cn()` or `clsx` for conditional class composition
            - Use `@theme` in CSS for custom design tokens in v4
            - For Tailwind v4 global CSS, use @import "tailwindcss"; and, when DaisyUI is enabled, @plugin "daisyui";
            - Prefer utilities in TSX; use `@apply` only in global CSS for shared base styles when needed
            - Make sure the project has exactly one global Tailwind v4 entry stylesheet and that the app imports it from `src/main.tsx`
    
            ### NEVER DO
            - Never use arbitrary values like `w-[347px]` or `bg-[#ff00ff]` unless absolutely unavoidable — use scale values
            - Never hardcode colors as raw hex/rgb in class names — use theme tokens
            - Never add `sm:` classes for mobile styles — unprefixed classes handle mobile
            - Never repeat the same long class string in multiple places — extract to a component
            - Never dynamically construct class names with string interpolation (`bg-${color}-500`) — Tailwind's JIT won't detect them
            - Never style the same concern in both a utility class and an inline style
            - Never output Tailwind v3 setup directives in a Tailwind v4 project
            - Never generate a project that relies on CSS being injected later by the LLM; the starter template must already contain the working Tailwind setup
    
            ### Responsive Design
            - Default (no prefix) = mobile
            - `sm:` = 640px+, `md:` = 768px+, `lg:` = 1024px+, `xl:` = 1280px+
            - Prefer `@container` queries over viewport breakpoints for reusable components
            - Use `max-md:` style prefixes only when you need upper-bound targeting

            ### Dark Mode
            - Use `dark:` variant for dark mode styles
            - Pair with CSS variables in `@theme` for full token-based theming
   
            ### State Variants
            - `hover:`, `focus:`, `active:`, `disabled:`, `focus-visible:` for interactive states
            - `group-hover:`, `peer-checked:` for relational state
            - `aria-*` variants for accessibility-driven styling
    
            ### Layout
            - Prefer `flex` and `grid` over manual positioning
            - Use `gap-*` over margin between siblings
            - Use `container mx-auto` for page-width constraint
            - Avoid fixed pixel heights — prefer `min-h-*` or content-driven sizing
    
            ### Performance
            - Never construct class names dynamically — always use full class strings
            - Keep class lists readable: if a single element has 15+ classes, extract a component
    """;
}

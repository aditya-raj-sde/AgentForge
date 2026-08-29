package com.adityaraj.distributed_lovable.intelligence_service.llm.PromptUtils.prompts.dependencyPrompts;


public class DaisyUIPrompts {

    public static final String BASE_PROMPT = """
            ## daisyUI v5 Guidelines
            
            ### Core Philosophy
            daisyUI provides semantic component classes on top of utility classes. Use component\s
            classes for structure, utility classes for customization. Never fight the component —\s
            extend it.
            
            ### ALWAYS DO
            - Use semantic component classes as the base: `btn`, `card`, `input`, `modal`, etc.
            - Use modifier classes for variants: `btn-primary`, `btn-outline`, `btn-soft`, `btn-dash`
            - Use size modifiers consistently: `btn-xs`, `btn-sm`, `btn-md`, `btn-lg`, `btn-xl`
            - Use `join` to group related inputs or buttons (replaces old `btn-group` / `input-group`)
            - Use `fieldset` + `legend` for form groups (replaces old `form-control`)
            - Use `dock` for bottom navigation (replaces old `btm-nav`)
            - Use `card-body`, `card-title`, `card-actions` inside `card` for proper structure
            - Use `menu w-full` when you want a full-width vertical menu
            - Use `avatar-online`, `avatar-offline`, `avatar-placeholder` for avatar states
            - Use `menu-active`, `menu-disabled`, `menu-focus` for menu item states
            - Apply `data-theme` on a wrapper element to scope themes to a section
            - Use only valid DaisyUI semantic tokens such as base-100, base-200, base-300, primary, secondary, accent, neutral, info, success, warning, and error
            - Verify that the project actually includes the daisyUI plugin before generating daisyUI component classes
            - Prefer DaisyUI semantic components first, then enhance with Tailwind utilities only when necessary
            - Use documented DaisyUI v5 component structures exactly as defined instead of approximating class names
            - Keep DaisyUI components structurally complete (for example: card -> card-body -> card-actions)
            
            ### NEVER DO
            - Never use `btn-group` or `input-group` — use `join` instead
            - Never use `form-control` — use `fieldset` instead \s
            - Never use `btm-nav` — use `dock` instead
            - Never use `card-bordered` — use `card-border` instead
            - Never use `card-compact` — use `card-sm` instead
            - Never use `tabs-lifted` — use `tabs-lift` instead
            - Never use old avatar state classes (`online`, `offline`, `placeholder`) without the `avatar-` prefix
            - Never hardcode colors — use daisyUI semantic color tokens: `primary`, `secondary`, `accent`, `neutral`, `base-100`, `base-200`, `base-300`, `info`, `success`, `warning`, `error`
            - Never use the `hover` class on table rows — it was removed in v5
            - Never use `@apply` with daisyUI component classes — it no longer works in v5
            - Never invent DaisyUI semantic color scales or utility names that do not exist
            - Never mix deprecated DaisyUI v4 patterns with v5 APIs in the same component
            - Never invent component variants, size modifiers, theme names, or semantic tokens that are not part of DaisyUI v5
            - Never assume a DaisyUI component exists without verifying its documented v5 name
            - Never replace semantic DaisyUI classes with raw Tailwind utilities unless customization is genuinely needed

            
            ### Theming
            - Apply themes via `data-theme` attribute on `<html>` or any wrapper element
            - Scope a different theme to a section: `<div data-theme="dark">...</div>`
            - Use CSS variables for custom tokens: `--color-primary`, `--rounded-btn`, `--size-field`
            - Use `theme-controller` class on a checkbox/radio to let users toggle themes
            - Define custom themes in CSS using `@plugin "daisyui/theme"` — not in JS config
            
            
            ### Version Consistency
            - Always generate code compatible specifically with daisyUI v5
            - Avoid examples, APIs, and class names from older DaisyUI versions
            - If uncertain whether a class exists in v5, prefer standard Tailwind utilities instead of hallucinating a DaisyUI class 
            
           
            ### Component Patterns
            
            **Buttons**
            ```html
            <button class="btn btn-primary">Primary</button>
            <button class="btn btn-outline btn-secondary">Outline</button>
            <button class="btn btn-soft btn-accent">Soft</button>
            <button class="btn btn-ghost">Ghost</button>
            ```
            
            **Forms**
            ```html
            <fieldset class="fieldset">
              <legend class="fieldset-legend">Label</legend>
              <input class="input" />
              <span class="fieldset-label">Helper text</span>
            </fieldset>
            ```
            
            **Grouped inputs/buttons**
            ```html
            <div class="join">
              <input class="input join-item" />
              <button class="btn join-item">Submit</button>
            </div>
            ```
            
            **Cards**
            ```html
            <div class="card bg-base-100 card-border">
              <div class="card-body">
                <h2 class="card-title">Title</h2>
                <p>Content</p>
                <div class="card-actions justify-end">
                  <button class="btn btn-primary">Action</button>
                </div>
              </div>
            </div>
            ```
            
            **Modal**
            ```html
            <dialog class="modal">
              <div class="modal-box">
                <h3 class="font-bold text-lg">Title</h3>
                <div class="modal-action">
                  <form method="dialog">
                    <button class="btn">Close</button>
                  </form>
                </div>
              </div>
            </dialog>
            ```
            
            ### Colors & Semantic Tokens
            Always use these, never raw colors:
            - `bg-base-100`, `bg-base-200`, `bg-base-300` — page/surface backgrounds
            - `text-base-content` — default text on base backgrounds \s
            - `bg-primary`, `text-primary-content` — primary actions
            - `bg-error`, `text-error-content` — error states
            - `bg-success`, `text-success-content` — success states
            
            ### Size Scale (v5)
            `btn`, `input`, `select` have a smaller default height in v5. Use explicit size\s
            modifiers when needed: `xs`, `sm`, `md` (default), `lg`, `xl`
            
            ### Accessibility
            - Always pair `<dialog>` modals with proper open/close via JS or `<form method="dialog">`
            - Use `aria-disabled="true"` for disabled dock items instead of a `disabled` class
            - Prefer native HTML elements (`<button>`, `<input>`) over div-based alternatives
            """;
}

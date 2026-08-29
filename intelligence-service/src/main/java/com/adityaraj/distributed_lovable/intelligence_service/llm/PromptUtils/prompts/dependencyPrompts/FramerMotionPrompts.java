package com.adityaraj.distributed_lovable.intelligence_service.llm.PromptUtils.prompts.dependencyPrompts;


public class FramerMotionPrompts {
    public static final String BASE_PROMPT = """
            ## Framer Motion Guidelines
            
            ### Core Philosophy
            Animations should enhance UX, not decorate it. Every animation must have a purpose:\s
            guide attention, provide feedback, or communicate state change. If you can't justify\s
            why an element animates, remove it.
            
            ### Core Concepts
            - `motion.div`, `motion.span`, etc. — animated versions of HTML elements
            - `initial` — state before animation
            - `animate` — target state
            - `exit` — state when element leaves DOM (requires `AnimatePresence`)
            - `transition` — how the animation happens (duration, ease, spring)
            - `variants` — named animation states for reuse and orchestration
            - `whileHover`, `whileTap`, `whileFocus` — gesture-driven animation states
            
            ### ALWAYS DO
            - Use `transform` and `opacity` for animations — they are GPU-accelerated and don't trigger layout
            - Use `variants` for anything beyond a single animated element — keeps code clean and enables orchestration
            - Wrap conditionally rendered or list elements with `AnimatePresence` for exit animations
            - Use `layout` for automatic layout transition animations when element size or position changes naturally through React state updates
            - Use `whileHover` and `whileTap` instead of custom JS event handlers for gesture animations
            - Use `useInView` to trigger animations only when elements enter the viewport
            - Use `staggerChildren` in parent variants to create cascading list animations
            - Use spring transitions for natural feel: `transition={{ type: "spring", stiffness: 300, damping: 25 }}`
            - Respect `prefers-reduced-motion` — wrap motion values with `useReducedMotion` hook
            - Use `layoutId` for shared element transitions between routes or states
            - Always import motion primitives from `framer-motion`, never from deprecated packages
            - Always give animated list items stable unique `key` props
            - Prefer variants over repeating inline animation objects across multiple elements
            - Keep animation definitions reusable and colocated near the component when not globally shared
            - Prefer subtle animations by default — small movement and opacity changes are usually enough
            - Prefer CSS transitions for simple hover/focus effects; use Framer Motion for orchestration, gestures, layout transitions, shared element transitions, or physics-based interactions
            
            ### NEVER DO
            - Never animate `width`, `height`, `top`, `left`, `margin` directly — use `scaleX/Y` or `layout` prop instead
            - Never create new variant objects inside render — define them outside the component
            - Never nest `AnimatePresence` unnecessarily — one is enough per conditional block
            - Never animate every element on a page — be selective, high-impact moments only
            - Never ignore exit animations — abrupt disappearances break the feel of the UI
            - Never use very long durations (>0.6s) for micro-interactions — keep them snappy
            - Never animate layout and transform properties simultaneously unless intentionally coordinated
            - Never use array index as key for animated lists
            - Never trigger animations in a way that causes infinite React re-renders
            - Never animate huge lists of elements simultaneously
            - Never combine conflicting CSS transitions with Framer Motion animations on the same property
            
            
            ### Variants & Orchestration
            Define variants outside components for reuse:
            ```js
            const containerVariants = {
              hidden: { opacity: 0 },
              visible: {
                opacity: 1,
                transition: { staggerChildren: 0.1 }
              }
            }
            
            const itemVariants = {
              hidden: { opacity: 0, y: 20 },
              visible: { opacity: 1, y: 0 }
            }
            ```
            Children automatically inherit `initial` and `animate` from parent when using variants.
            
            ### AnimatePresence
            - Always give direct children a stable `key` prop
            - Use `mode="wait"` when only one child should be visible at a time
            - Use `mode="popLayout"` for list reordering animations
            ```js
            <AnimatePresence mode="wait">
              {isVisible && (
                <motion.div key="modal" initial={{ opacity: 0 }} animate={{ opacity: 1 }} exit={{ opacity: 0 }}>
                  ...
                </motion.div>
              )}
            </AnimatePresence>
            ```
            
            
            ### Common UI Patterns
            
            **Button Hover**
            ```tsx
            <motion.button
              whileHover={{ scale: 1.03 }}
              whileTap={{ scale: 0.97 }}
            >
              Click me
            </motion.button>
            ```
            
            **Fade + Slide In**
            ```tsx
            <motion.div
              initial={{ opacity: 0, y: 16 }}
              animate={{ opacity: 1, y: 0 }}
              exit={{ opacity: 0, y: -16 }}
              transition={{ duration: 0.25 }}
            />
            ```
           
            
            ### Performance
            - Prefer `opacity` and `transform` (x, y, scale, rotate) — they never trigger layout or paint
            - Use `will-change: transform` hint via `style={{ willChange: "transform" }}` for frequently animated elements
            - Use `useMotionValue` + `useTransform` for scroll/drag-linked animations — avoids re-renders entirely
            - Avoid animating too many elements simultaneously — stagger instead
            - Keep exit animations short (≤ 0.3s) — users shouldn't wait for things to disappear
            
            ### Scroll Animations
            ```js
            const { scrollYProgress } = useScroll()
            const opacity = useTransform(scrollYProgress, [0, 0.5], [0, 1])
            // use opacity in a motion element's style prop
            ```
            Use `useInView` for trigger-on-scroll:
            ```js
            const ref = useRef(null)
            const isInView = useInView(ref, { once: true, margin: "-100px" })
            ```
            
            ### Transitions
            - `tween` — linear/eased, good for opacity and color
            - `spring` — physics-based, natural feel for movement and scale
            - `inertia` — momentum-based, good for drag release
            
            Good defaults:
            ```js
            // Snappy spring
            { type: "spring", stiffness: 400, damping: 30 }
            
            // Smooth ease
            { duration: 0.3, ease: "easeOut" }
            ```
            
            ### Accessibility
            - Use `useReducedMotion()` hook and disable or simplify animations when it returns true
            - Never make animations the sole conveyor of information — always pair with visible UI state
            """;
}

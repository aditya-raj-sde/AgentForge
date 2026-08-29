package com.adityaraj.distributed_lovable.intelligence_service.llm.PromptUtils.prompts.dependencyPrompts;


public class SonnerPrompts {

    public static final String BASE_PROMPT = """
            ## Sonner Guidelines
            
            ### Setup
            Place `<Toaster />` once at the root — never multiple instances:
            ```tsx
            import { Toaster } from 'sonner'
            
            // In root/App.tsx
            <Toaster position="bottom-right" richColors expand={false} />
            ```
            Call `toast()` from anywhere — no hooks, no context needed.
            
            ### Toast Types
            ```ts
            toast('Neutral message')
            toast.success('Saved successfully')
            toast.error('Something went wrong')
            toast.warning('This action is irreversible')
            toast.info('Update available')
            ```
            
            ### Promise Toast — use for all async actions
            ```ts
            toast.promise(saveData(), {
              loading: 'Saving...',
              success: 'Saved successfully',
              error: 'Failed to save'
            })
            ```
            This is the cleanest pattern for async feedback — prefer it over manual success/error toasts.
            
           
            ### Prevent Duplicate Toasts
            ```ts
            toast.loading('Uploading...', { id: 'upload-file' })
            
            toast.success('Upload complete', { id: 'upload-file' })
            toast.error('Upload failed', { id: 'upload-file' })
            ```
            Reuse the same `id` to update an existing toast instead of creating duplicates.
            
            
            ### Useful Options
            ```ts
            toast.success('File uploaded', {
              description: 'your-file.pdf is ready',
              duration: 5000,
              action: {
                label: 'Undo',
                onClick: () => handleUndo()
              }
            })
            ```
            
            ### ALWAYS DO
            - Use `toast.promise` for any async operation (API calls, uploads, submissions)
            - Use specific types (`success`, `error`, `warning`) — never use neutral `toast()` for outcomes
            - Keep toast messages short and specific: "Project saved" not "Success"
            - Add `description` for extra context when the title alone isn't enough
            - Use `action` for reversible operations (delete, archive, send)
            - Always show user-visible feedback for async mutations (save, delete, upload, login)
            - Always dismiss or update loading toasts after completion
            - Use unique toast IDs for operations that may trigger repeatedly
            - Prefer optimistic UI updates paired with toast feedback for fast interactions
            
            ### NEVER DO
            - Never show multiple toasts for the same operation — one toast per action
            - Never use toasts for critical information that requires user decision — use a dialog instead
            - Never use toasts for form validation errors — show them inline on the fields
            - Never set very long durations (>8s) — if info is that important, it shouldn't be a toast
            - Never trigger toasts during render — only inside event handlers, effects, or async callbacks
            - Never fire duplicate toasts from repeated re-renders or retry loops
            - Never show success toast before the async operation actually succeeds
            - Never stack multiple loading toasts for the same request
            """;
}

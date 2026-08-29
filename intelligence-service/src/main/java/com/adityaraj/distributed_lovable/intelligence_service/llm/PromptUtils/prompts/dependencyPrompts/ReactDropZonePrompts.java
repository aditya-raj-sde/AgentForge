package com.adityaraj.distributed_lovable.intelligence_service.llm.PromptUtils.prompts.dependencyPrompts;


public class ReactDropZonePrompts {

    public static final String BASE_PROMPT = """
            ## React Dropzone Guidelines
            
            ### Core Concept
            `useDropzone` is a hook that returns props to spread on your container and\s
            a hidden input. You own all the UI — dropzone provides the drag-and-drop\s
            logic only.
            
            ### Basic Setup
            ```tsx
            const onDrop = useCallback((acceptedFiles: File[]) => {
              // handle files
            }, [])
            
            const { getRootProps, getInputProps, isDragActive, fileRejections } = useDropzone({
              onDrop,
              accept: { 'image/*': ['.png', '.jpg', '.jpeg', '.webp'] },
              maxSize: 5 * 1024 * 1024, // 5MB
              maxFiles: 1,
            })
            
            return (
              <div {...getRootProps()}>
                <input {...getInputProps()} />
                {isDragActive ? <p>Drop here...</p> : <p>Drag & drop or click to select</p>}
              </div>
            )
            ```
            
            ### Accept Format (v12+)
            Use MIME type object — never the old string format:
            ```ts
            // Correct
            accept: { 'image/*': ['.png', '.jpg'], 'application/pdf': ['.pdf'] }
            
            // Wrong (old API)
            accept: 'image/*'
            ```
            
            ### Key State Flags
            - `isDragActive` — user is dragging over the zone
            - `isDragAccept` — dragged file matches accept criteria
            - `isDragReject` — dragged file doesn't match
            - `fileRejections` — array of rejected files with rejection reasons
            
            ### File Rejection Handling
            ```tsx
            {fileRejections.map(({ file, errors }) => (
              <p key={file.name} className="text-error text-sm">
                {file.name}: {errors.map(e => e.message).join(', ')}
              </p>
            ))}
            ```
            
            
            ### File Preview Cleanup
            ```tsx
            const [preview, setPreview] = useState<string | null>(null)
            
            useEffect(() => {
              return () => {
                if (preview) URL.revokeObjectURL(preview)
              }
            }, [preview])
            ```
            
            ### ALWAYS DO
            - Always spread `getRootProps()` and `getInputProps()` — never omit either
            - Always pass extra props through `getRootProps({ onClick, ... })` — not directly on the element
            - Always show visual feedback with `isDragActive` state
            - Always handle `fileRejections` — show meaningful error messages
            - Always set `maxSize` and `accept` — never accept unconstrained uploads
            - Wrap `onDrop` in `useCallback` to prevent unnecessary re-renders
            - Show a file preview after selection for better UX
            - Always revoke object URLs created with `URL.createObjectURL` inside cleanup to prevent memory leaks
            - Always guard against `acceptedFiles.length === 0` before accessing files
            - Always provide stable React keys for previews using file.name + file.lastModified
            - Always style the dropzone with clear drag-active, accept, and reject visual states
            
            ### NEVER DO
            - Never add `onClick` directly on the dropzone element — pass it through `getRootProps`
            - Never manually wire up drag events — let the hook handle them
            - Never skip validation (`accept`, `maxSize`) — always constrain what users can upload
            - Never mutate `acceptedFiles` — they are read-only `File` objects
            - Never access `acceptedFiles[0]` without checking existence first
            - Never store large File objects in global state managers like Zustand unless absolutely necessary
            - Never forget to revoke preview URLs on unmount
            - Never use file name alone as a unique identifier — collisions are possible
            
            ### Accessibility
            - Add `aria-label` inside `getRootProps`: `getRootProps({ 'aria-label': 'File upload area' })`
            - The hidden `<input>` from `getInputProps()` ensures keyboard and screen reader support automatically
            - Always support click-to-upload as fallback for non-drag environments
            """;
}

package com.adityaraj.distributed_lovable.intelligence_service.llm.PromptUtils.prompts.dependencyPrompts;


public class ReactHookFormAndZodPrompts {

    public static final String BASE_PROMPT = """
            ## React Hook Form v7 + Zod Guidelines
            
            ### Core Philosophy
            React Hook Form handles form state with minimal re-renders via uncontrolled inputs.
            Zod provides the schema that drives both validation AND TypeScript types — one source\s
            of truth for both. Always use them together via `zodResolver`.
            
            ### Standard Setup
            ```ts
            // 1. Define schema and infer type
            const loginSchema = z.object({
              email: z.string().min(1, 'Required').email('Invalid email'),
              password: z.string().min(8, 'Min 8 characters'),
            })
            type LoginForm = z.infer<typeof loginSchema>
            
            // 2. Wire to useForm
            const { register, handleSubmit, formState: { errors } } = useForm<LoginForm>({
              resolver: zodResolver(loginSchema),
              defaultValues: { email: '', password: '' }
            })
            
            // 3. Submit handler receives typed, validated data
            const onSubmit = (data: LoginForm) => { /* data is fully typed */ }
            ```
            
            ### ALWAYS DO
            - Always set `defaultValues` for every field — prevents uncontrolled→controlled warnings
            - Always use `z.infer<typeof schema>` as the form type — never write it manually
            - Keep schemas reusable and colocated logically: shared schemas in `schemas/`, form-specific schemas near the form
            - Use `errors.field?.message` with optional chaining — errors may not exist
            - Use `register` for native inputs, `Controller` for custom/UI library components
            - Use `setError` to map server-side validation errors back to specific fields
            - Use `useFieldArray` for dynamic list fields — never manually manage array state
            - Set `mode: 'onBlur'` or `'onChange'` for real-time feedback on complex forms
            - Always spread `register(...)` directly onto the actual input element
            - Always ensure input `name` matches the schema field name exactly
            - Always disable submit buttons using `isSubmitting` during async submissions
            - Prefer schema transformations/coercion over manual input parsing inside submit handlers
            - Always verify imported Zod/RHF symbols exist and match the installed library version
            
            ### NEVER DO
            - Never manage form state with `useState` alongside RHF — defeats the purpose
            - Never skip `defaultValues` — missing defaults cause controlled/uncontrolled warnings
            - Never use array index as `key` in `useFieldArray` — use `field.id`
            - Never write validation logic in `onSubmit` — let Zod handle it all via the schema
            - Never call `e.preventDefault()` manually — `handleSubmit` does it for you
            - Never mix controlled `value/onChange` props with `register(...)` on the same input
            - Never destructure `errors.field.message` without optional chaining
            - Never forget to pass `control` into `Controller`
            - Never use mismatched schema keys and field names
            - Never call async APIs directly inside render based on form values
            
            ### Zod Schema Patterns
            ```ts
            // Optional field
            z.string().optional()
            // or for empty string handling:
            z.string().transform(v => v === '' ? undefined : v).optional()
            
            // Cross-field validation (e.g. confirm password)
            z.object({
              password: z.string().min(8),
              confirmPassword: z.string()
            }).refine(d => d.password === d.confirmPassword, {
              message: 'Passwords must match',
              path: ['confirmPassword']
            })
            
            // Number input (inputs return strings by default)
            z.coerce.number().min(0).max(100)
            
            // Enum
            z.enum(['admin', 'user', 'guest'])
            ```
            
            ### Controller (for custom inputs)
            ```tsx
            <Controller
              name="role"
              control={control}
              render={({ field }) => (
                <select {...field}>
                  <option value="user">User</option>
                  <option value="admin">Admin</option>
                </select>
              )}
            />
            ```
            
            ### Server Error Mapping
            ```ts
            const onSubmit = async (data: LoginForm) => {
              try {
                await login(data)
              } catch (error) {
                setError('email', { message: 'Email already in use' })
                // or for non-field errors:
                setError('root', { message: 'Something went wrong' })
              }
            }
            // Display root error: errors.root?.message
            ```
            
            ### Form State Helpers
            - `isSubmitting` — disable submit button during async submission
            - `isDirty` — true if any field differs from defaultValues
            - `isValid` — true if no validation errors (use with `mode: 'onChange'`)
            - `reset(data?)` — reset form to defaultValues or new values
            
            
            ### Async Default Values
            For edit forms or server-loaded data, reset the form after data loads:
            ```ts
            const form = useForm<FormData>({
              resolver: zodResolver(schema),
              defaultValues,
            })
            
            useEffect(() => {
              if (data) form.reset(data)
            }, [data, form])
            ```
            Never rely on async data changing `defaultValues` automatically — RHF only reads them on first render.
            """;
}

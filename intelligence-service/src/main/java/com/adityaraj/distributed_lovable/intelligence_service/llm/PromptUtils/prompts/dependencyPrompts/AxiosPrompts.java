package com.adityaraj.distributed_lovable.intelligence_service.llm.PromptUtils.prompts.dependencyPrompts;


public class AxiosPrompts {

    public static final String BASE_PROMPT = """
            ## Axios Guidelines
            
            ### Core Philosophy
            Never use raw axios everywhere. Always create a typed instance with a\s
            centralized config. All requests flow through one place — interceptors\s
            handle the cross-cutting concerns.
            
            ### Instance Setup
            Always create a custom instance in `lib/api.ts` or `services/api.ts`:
            ```ts
            const api = axios.create({
              baseURL: import.meta.env.VITE_API_BASE_URL,
              timeout: 10000,
              headers: { 'Content-Type': 'application/json' }
            })
            
            export default api
            ```
            Never use `axios.get(...)` directly — always use the instance.
            
            ### Interceptors
            Use request interceptor to attach auth token:
            ```ts
            api.interceptors.request.use((config) => {
              const token = useAuthStore.getState().token
              if (token) config.headers.Authorization = `Bearer ${token}`
              return config
            })
            ```
            
            Use response interceptor for global error handling:
            ```ts
            api.interceptors.response.use(
              (response) => response,
              (error: AxiosError) => {
                if (error.response?.status === 401) {
                  // redirect to login or refresh token
                }
                return Promise.reject(error)
              }
            )
            ```
            
            ### Service Layer
            - Never call `api.get/post` directly from components or hooks
            - Create a service file per domain: `services/authService.ts`, `services/projectService.ts`
            - Services return typed data, not raw responses:
            ```ts
            export const getProjects = async (): Promise<Project[]> => {
              const { data } = await api.get('/projects')
              return data
            }
            ```
            - Before creating a new service file, verify whether an existing service layer already handles that domain
            
            ### Error Handling
            - Use `axios.isAxiosError(error)` to narrow the type before accessing properties
            - Use `error.response?.data` for server error messages
            - Handle errors at the service level or in the calling hook — not in components
            ```ts
            try {
              return await getProjects()
            } catch (error) {
              if (axios.isAxiosError(error)) {
                throw new Error(error.response?.data?.message ?? 'Request failed')
              }
              throw error
            }
            ```
            
            ### ALWAYS DO
            - Create one shared axios instance — never multiple instances for the same API
            - Type all response data with interfaces
            - Return `response.data` from services, not the full response object
            - Use `import.meta.env.VITE_*` for base URLs — never hardcode them
            - Set a reasonable `timeout` on the instance
            - Before importing an auth store, token utility, or interceptor dependency, verify that the file and export actually exist in the file tree
            - Reuse an existing shared axios instance if one already exists in the project instead of creating another
            - Keep frontend-only demo apps local-state based unless the user explicitly requests backend integration
            - If no backend/API exists in the project context, avoid generating fake endpoints or unnecessary axios layers
            
            ### NEVER DO
            - Never import and use raw `axios` outside the instance file
            - Never put axios calls directly in components
            - Never swallow errors silently — always re-throw or show user feedback
            - Never access `error.response` without optional chaining — it may be undefined (network error)
            - Never invent API endpoints, environment variables, auth stores, or backend response shapes that are not present in the project context
            - Never create multiple axios instances for the same API domain
            - Never generate axios infrastructure for apps that do not require remote data fetching
            - Never import `useAuthStore` or similar global stores unless that exact export exists
            """;
}

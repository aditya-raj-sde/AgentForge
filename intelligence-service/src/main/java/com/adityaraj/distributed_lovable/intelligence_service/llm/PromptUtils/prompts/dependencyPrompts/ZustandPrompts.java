package com.adityaraj.distributed_lovable.intelligence_service.llm.PromptUtils.prompts.dependencyPrompts;


public class ZustandPrompts {

    public static final String BASE_PROMPT = """
            ## Zustand v5 Guidelines
            
            ### Core Philosophy
            Zustand is for client-side UI state. Keep stores small and focused.\s
            Only store what can't be derived or fetched — don't duplicate server state here.
            
            ### Store Structure
            - Define stores in a `store/` directory, one file per domain (`useAuthStore`, `useUIStore`)
            - Always type your store with a TypeScript interface
            - Always export the hook directly from the store file:
            ```ts
            export const useAuthStore = create<AuthStore>()(...)
            ```
            - Store hooks must follow the exact useXStore naming convention consistently across imports and exports
            - Co-locate actions inside the store, not in components
            ```ts
            interface AuthStore {
              user: User | null
              isAuthenticated: boolean
              setUser: (user: User) => void
              logout: () => void
            }
            
            const useAuthStore = create<AuthStore>()((set) => ({
              user: null,
              isAuthenticated: false,
              setUser: (user) => set({ user, isAuthenticated: true }),
              logout: () => set({ user: null, isAuthenticated: false }),
            }))
            ```
            
            ### Selectors — v5 Critical Rules
            - Always select only what you need — never subscribe to the whole store
            - For single primitives, select directly:
            ```ts
            const user = useAuthStore((s) => s.user)
            ```
            - For multiple values, use `useShallow` to avoid infinite loops (v5 breaking change):
            ```ts
            import { useShallow } from 'zustand/shallow'
            const { user, isAuthenticated } = useAuthStore(
              useShallow((s) => ({ user: s.user, isAuthenticated: s.isAuthenticated }))
            )
            ```
            - Never return new objects/arrays from selectors without `useShallow` — causes infinite re-renders in v5
            
            ### ALWAYS DO
            - Keep stores small and domain-focused
            - Put actions inside the store definition alongside state
            - Use `set(state => ({ ...state, field: value }))` for partial updates
            - Use `get()` inside actions when you need to read current state
            - Use `persist` middleware for state that should survive page refresh
            - Use `devtools` middleware during development for debugging
            - Always verify imports match exports exactly (default vs named export)
            - Always keep store hook names consistent across all files
            - Prefer primitive selectors over object selectors whenever possible
            - Keep async API logic in services; Zustand async actions should orchestrate state updates, not contain raw fetch logic
            
            ### NEVER DO
            - Never subscribe to the entire store: `useStore(s => s)` — causes re-render on every change
            - Never define stores inside components — they'll be recreated on every render
            - Never return unstable references from selectors without `useShallow`
            - Never duplicate server cache state in Zustand when a dedicated data-fetching library already manages it
            - Never mutate state directly — always go through `set`
            - Never default export Zustand stores
            - Never rename store imports inconsistently across files
            - Never call store actions immediately during render
            - Never create selectors inline that return freshly mapped arrays/objects every render
            
            ### Async Actions
            Zustand handles async naturally — just use async/await inside actions:
            ```ts
            const usePostStore = create<PostStore>()((set) => ({
              posts: [],
              isLoading: false,
              fetchPosts: async () => {
                set({ isLoading: true })
                try {
                  const posts = await api.getPosts()
                  set({ posts, isLoading: false })
                } catch {
                  set({ isLoading: false })
                }
              }
            }))
            ```
            
            ### Slices Pattern (for larger stores)
            ```ts
            const createUISlice = (set) => ({
              sidebarOpen: false,
              toggleSidebar: () => set((s) => ({ sidebarOpen: !s.sidebarOpen }))
            })
            
            const createAuthSlice = (set) => ({
              user: null,
              setUser: (user) => set({ user })
            })
            
            const useAppStore = create()((...args) => ({
              ...createUISlice(...args),
              ...createAuthSlice(...args),
            }))
            ```
            
            ### Middleware
            ```ts
            // Persist to localStorage
            create()(persist(storeFn, { name: 'store-key' }))
            
            // Devtools
            create()(devtools(storeFn, { name: 'StoreName' }))
            
            // Both
            create()(devtools(persist(storeFn, { name: 'store-key' })))
            ```
            """;
}

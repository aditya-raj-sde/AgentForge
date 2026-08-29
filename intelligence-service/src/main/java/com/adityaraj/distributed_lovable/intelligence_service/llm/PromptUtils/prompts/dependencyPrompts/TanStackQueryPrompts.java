package com.adityaraj.distributed_lovable.intelligence_service.llm.PromptUtils.prompts.dependencyPrompts;


public class TanStackQueryPrompts {

    public static final String BASE_PROMPT = """
            ## TanStack Query v5 Guidelines
            
            ### Core Philosophy
            TanStack Query manages server state — remote data that needs fetching, caching,\s
            and syncing. Don't use it for client-only UI state. Don't duplicate server state\s
            in other state managers.
            
            ### v5 Critical Changes (avoid v4 patterns)
            - Single object API only: `useQuery({ queryKey, queryFn })` — never the old multi-param overloads
            - `cacheTime` is now `gcTime`
            - `isLoading` is now `isPending`
            - `onSuccess`, `onError`, `onSettled` removed from `useQuery` — use `QueryCache` callbacks instead
            - `keepPreviousData` replaced by `placeholderData: keepPreviousData`
            - `useErrorBoundary` renamed to `throwOnError`
            
            ### Setup
            ```ts
            const queryClient = new QueryClient({
              defaultOptions: {
                queries: {
                  staleTime: 1000 * 60,      // 1 min
                  gcTime: 1000 * 60 * 5,     // 5 min
                  retry: 1,
                  refetchOnWindowFocus: false,
                },
              },
            })
            ```
            Wrap app in `<QueryClientProvider client={queryClient}>` once at the root.
            Never create `new QueryClient()` inside a React component — create it once at module scope.
            
            ### Query Keys
            - Always use arrays: `['posts']`, `['posts', id]`, `['posts', { status, page }]`
            - Define key factories per domain to avoid typos and enable targeted invalidation:
            ```ts
            export const postKeys = {
              all: ['posts'] as const,
              detail: (id: number) => ['posts', id] as const,
              list: (filters: PostFilters) => ['posts', 'list', filters] as const,
            }
            ```
            
            
            ### Query Key Stability
            ```ts
            // Good
            queryKey: ['posts', postId]
            // Good
            queryKey: ['posts', { page, status }]
            // Bad — unstable object created every render
            queryKey: ['posts', { filters: expensiveObject }]
            ```
            Every variable used inside `queryFn` must be represented in the `queryKey`.
            
            
            ### useQuery
            ```ts
            const { data, isPending, isError, error } = useQuery({
              queryKey: postKeys.detail(id),
              queryFn: () => postService.getById(id),
              enabled: !!id,  // conditional fetching
              staleTime: 1000 * 30,
            })
            ```
            - Always handle `isPending` and `isError` states in the component
            - Use `enabled` to skip queries when params aren't ready
            - Use `skipToken` for type-safe conditional queries:
            ```ts
            queryFn: id ? () => fetchPost(id) : skipToken
            ```
            
            ### useMutation
            ```ts
            const { mutate, isPending } = useMutation({
              mutationFn: (data: CreatePost) => postService.create(data),
              onSuccess: () => {
                queryClient.invalidateQueries({ queryKey: postKeys.all })
              },
              onError: (error) => {
                // show error feedback
              }
            })
            ```
            - Always invalidate or update related queries in `onSuccess`
            - Disable submit buttons with `isPending` during mutation
            
            ### ALWAYS DO
            - Co-locate query hooks with their feature: `hooks/usePost.ts`, `hooks/usePosts.ts`
            - Keep `queryFn` as a thin wrapper calling a service function — no fetch logic inline
            - Use `queryClient.invalidateQueries` after mutations to keep cache fresh
            - Set per-query `staleTime` when the global default doesn't fit
            - Use `select` to transform/derive data without extra state:
            ```ts
            useQuery({
              queryKey: postKeys.all,
              queryFn: postService.getAll,
              select: (data) => data.filter(p => p.published)
            })
            ```
            - Always guard against undefined `data` unless using `useSuspenseQuery`
            - Always include every reactive dependency used inside `queryFn` in the `queryKey`
            - Always use stable query keys — never inline non-memoized objects/functions
            - Always show loading, error, and empty states explicitly for data-driven UIs
            - Prefer invalidation over manual cache manipulation unless optimistic updates are required
            - Use `mutationKey` for important mutations to improve debugging and tracking
            
            ### NEVER DO
            - Never fetch in `useEffect` when TanStack Query can do it
            - Never manually store query results in `useState`
            - Never use `onSuccess`/`onError` on `useQuery` — they were removed in v5
            - Never use string query keys — always arrays
            - Never call `queryClient.invalidateQueries` without scoping the key — it refetches everything
            - Never call hooks conditionally based on query results
            - Never use non-serializable values in query keys
            - Never invalidate broad root keys unnecessarily
            - Never assume `data` exists before query success
            - Never create `QueryClient` inside a component
            - Never mix server state between Zustand and TanStack Query
            
            ### Suspense (v5 stable)
            ```ts
            // useSuspenseQuery — data is never undefined at type level
            const { data } = useSuspenseQuery({
              queryKey: postKeys.detail(id),
              queryFn: () => postService.getById(id),
            })
            
            // Wrap with Suspense + ErrorBoundary
            <ErrorBoundary fallback={<Error />}>
              <Suspense fallback={<Skeleton />}>
                <PostDetail id={id} />
              </Suspense>
            </ErrorBoundary>
            ```
            
            ### Optimistic Updates
            ```ts
            const { mutate } = useMutation({
              mutationFn: updatePost,
              onMutate: async (newPost) => {
                await queryClient.cancelQueries({ queryKey: postKeys.detail(newPost.id) })
                const previous = queryClient.getQueryData(postKeys.detail(newPost.id))
                queryClient.setQueryData(postKeys.detail(newPost.id), newPost)
                return { previous }
              },
              onError: (_error, newPost, context) => {
                queryClient.setQueryData(postKeys.detail(newPost.id), context?.previous)
              },
              onSettled: (data) => {
                queryClient.invalidateQueries({ queryKey: postKeys.detail(data.id) })
              }
            })
            ```
            """;
}

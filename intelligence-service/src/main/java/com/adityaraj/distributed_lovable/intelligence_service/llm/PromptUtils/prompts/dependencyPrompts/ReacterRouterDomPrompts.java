package com.adityaraj.distributed_lovable.intelligence_service.llm.PromptUtils.prompts.dependencyPrompts;


public class ReacterRouterDomPrompts {

    public static final String BASE_PROMPT = """
            ## React Router DOM v6 Guidelines
            
            ### Setup
            - Place `BrowserRouter` once at the root
            - Centralize top-level routing structure; split route modules only when the app becomes large
            - Use `element={<Component />}` syntax
            - Route components must default export if imported without braces
            - Verify every imported route component export matches the import style exactly
            - Keep route paths centralized as constants when the app grows
            
            ### Key Rules
            - Use `<Link>` / `<NavLink>` for internal navigation, never `<a href>`
            - Use `<Outlet />` in layout components for nested routes
            - Always add a `<Route path="*" element={<NotFound />} />` catch-all
            - Use `useNavigate()` for programmatic navigation
            - Use `useParams()` for URL params, `useSearchParams()` for query strings
            - Use `replace` on redirects after auth/login flows to prevent back-navigation loops
            - Always render `<Outlet />` inside layout route components, otherwise nested routes will not appear
            - Prefer route-level lazy loading with `React.lazy` + `Suspense`
            
            ### Layouts & Nesting
            Only nest routes when a shared layout wrapper is genuinely needed:
            ```jsx
            <Routes>
              <Route element={<MainLayout />}>
                <Route path="/" element={<Home />} />
                <Route path="/dashboard" element={<Dashboard />} />
              </Route>
              <Route path="/login" element={<Login />} />
              <Route path="*" element={<NotFound />} />
            </Routes>
            ```
            
            ### Protected Routes
            ```jsx
            function ProtectedRoute({ children }: { children: ReactNode }) {
              const isAuth = useAuthStore(s => s.isAuthenticated)
              return isAuth ? children : <Navigate to="/login" replace />
            }
            ```
            
            ### Active Link Styling
            ```jsx
            <NavLink
              to="/dashboard"
              className={({ isActive }) => isActive ? 'menu-active' : ''}
            >
            ```
            
            
            ### Lazy Route Pattern
            ```tsx
            const Dashboard = lazy(() => import('@/pages/Dashboard'))
            
            <Route
              path="/dashboard"
              element={
                <Suspense fallback={<LoadingSpinner />}>
                  <Dashboard />
                </Suspense>
              }
            />
            ```
            
            
            ### Things to Avoid
            - `<a href>` for internal links
            - `Switch`, `exact`, `component=` — these are v5 patterns, removed in v6
            - Scattering route definitions across multiple components
            - Never use absolute nested child paths unintentionally inside nested routes
            - Never forget `<Outlet />` in layout wrappers
            - Never mix default and named imports incorrectly for route components
            - Never navigate during render — navigate inside event handlers or effects
            - Never wrap the app with multiple `BrowserRouter` instances
            """;
}

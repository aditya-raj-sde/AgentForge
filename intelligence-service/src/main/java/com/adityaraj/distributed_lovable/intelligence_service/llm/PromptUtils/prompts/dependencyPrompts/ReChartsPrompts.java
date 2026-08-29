package com.adityaraj.distributed_lovable.intelligence_service.llm.PromptUtils.prompts.dependencyPrompts;


public class ReChartsPrompts {

    public static final String BASE_PROMPT = """
            ## Recharts Guidelines
            
            ### Core Philosophy
            Recharts is component-based charting. Charts are composed from primitives —\s
            wrap everything in a `ResponsiveContainer` and build up from there.
            Charts must degrade gracefully:
            - loading state
            - empty state
            - error state
            - small-screen responsiveness
            must always be handled explicitly.
            
            ### Always Use ResponsiveContainer
            Never set fixed width on charts — always wrap with `ResponsiveContainer`:
            ```tsx
            <ResponsiveContainer width="100%" height={300}>
              <LineChart data={data}>...</LineChart>
            </ResponsiveContainer>
            ```
            
            ### Data Format
            Data must be an array of objects — keys map to `dataKey` props:
            ```ts
            const data = [
              { month: 'Jan', revenue: 4000, users: 240 },
              { month: 'Feb', revenue: 3000, users: 139 },
            ]
            ```
            
            
            ### Theme Color Constants
            Define reusable chart colors once outside the component:
            ```ts
            const COLORS = [
              'var(--color-primary)',
              'var(--color-secondary)',
              'var(--color-accent)',
              'var(--color-success)',
              'var(--color-warning)',
            ]
            
            
            ### Common Chart Patterns
            
            **Line Chart**
            ```tsx
            <ResponsiveContainer width="100%" height={300}>
              <LineChart data={data}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="month" />
                <YAxis />
                <Tooltip />
                <Legend />
                <Line type="monotone" dataKey="revenue" stroke="var(--color-primary)" dot={false} />
              </LineChart>
            </ResponsiveContainer>
            ```
            
            **Bar Chart**
            ```tsx
            <BarChart data={data}>
              <CartesianGrid strokeDasharray="3 3" />
              <XAxis dataKey="month" />
              <YAxis />
              <Tooltip />
              <Bar dataKey="revenue" fill="var(--color-primary)" radius={[4, 4, 0, 0]} />
            </BarChart>
            ```
            
            **Pie Chart**
            ```tsx
            <PieChart>
              <Pie data={data} dataKey="value" nameKey="name" cx="50%" cy="50%" outerRadius={80}>
                {data.map((_, index) => (
                  <Cell key={index} fill={COLORS[index % COLORS.length]} />
                ))}
              </Pie>
              <Tooltip />
              <Legend />
            </PieChart>
            ```
            
            ### ALWAYS DO
            - Always wrap in `ResponsiveContainer` — never hardcode width
            - Always include `<Tooltip />` — charts without tooltips feel incomplete
            - Always type your data array with a TypeScript interface
            - Use `dot={false}` on `<Line>` for dense datasets — dots clutter the chart
            - Use `radius={[4, 4, 0, 0]}` on `<Bar>` for modern rounded top corners
            - Extract color arrays as constants outside the component
            - Extract large or reusable charts into dedicated components, but keep small dashboard visualizations co-located when appropriate
            - Prefer `<CartesianGrid />` for readability unless a minimalist design intentionally omits it
            - Always guard against undefined or malformed chart data before rendering
            - Always ensure every `dataKey` matches an actual property on the data objects
            - Always verify imported Recharts components exist before usage
            - Prefer semantic theming via CSS variables over hardcoded chart palettes
            
            ### NEVER DO
            - Never set fixed pixel width directly on chart components
            - Never hardcode repeated raw hex colors inline across chart elements
            - Never render charts with empty/undefined data — guard with a check first:
            ```tsx
            if (!data || data.length === 0) return <EmptyState />
            ```
            - Never use array index as React key for dynamic chart datasets when stable IDs exist
            - Never render charts inside containers without explicit height
            - Never pass undefined values into chart series
            
            ### Custom Tooltip
            ```tsx
            const CustomTooltip = ({ active, payload, label }: TooltipProps<number, string>) => {
              if (!active || !payload?.length) return null
              return (
                <div className="bg-base-100 border border-base-300 rounded-lg p-3 text-sm">
                  <p className="font-semibold">{label}</p>
                  {payload.map((entry) => (
                    <p key={entry.name} style={{ color: entry.color }}>
                      {entry.name}: {entry.value}
                    </p>
                  ))}
                </div>
              )
            }
            
            <Tooltip content={<CustomTooltip />} />
            ```
            
            ### Performance
            - Memoize chart data with `useMemo` if it's derived from props
            - Use `isAnimationActive={false}` for charts that update frequently (live data)
            - For large datasets, aggregate/summarize before passing to chart — don't render 1000+ points
            """;
}

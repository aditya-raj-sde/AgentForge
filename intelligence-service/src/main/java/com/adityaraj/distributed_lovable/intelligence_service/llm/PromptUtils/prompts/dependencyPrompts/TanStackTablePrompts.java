package com.adityaraj.distributed_lovable.intelligence_service.llm.PromptUtils.prompts.dependencyPrompts;


public class TanStackTablePrompts {

    public static final String BASE_PROMPT = """
            ## TanStack Table v8 Guidelines
            
            ### Core Philosophy
            TanStack Table is headless — it provides logic, state, and APIs but zero UI.\s
            You own the markup and styles completely. Think of it as a smart data model\s
            that tells you what to render, not how to render it.
            
            ### Setup
            Always type your data first — everything flows from it:
            ```ts
            interface User {
              id: number
              name: string
              email: string
              role: string
            }
            
            const columnHelper = createColumnHelper<User>()
            ```
            
            ### Column Definitions
            ```ts
            const columns = [
              columnHelper.accessor('name', {
                header: 'Name',
                cell: (info) => info.getValue(),
              }),
              columnHelper.accessor('email', {
                header: 'Email',
              }),
              columnHelper.display({
                id: 'actions',
                header: 'Actions',
                cell: ({ row }) => <ActionsMenu row={row.original} />
              }),
            ]
            ```
            - Use `accessor` for data columns — it provides full type safety
            - Use `display` for non-data columns (actions, checkboxes, expanders)
            - Define columns outside the component or memoize with `useMemo`
            
            ### Basic Table Instance
            ```ts
               const table = useReactTable({
                  data,
                  columns,
                  getCoreRowModel: getCoreRowModel(),
                  getSortedRowModel: getSortedRowModel(),
                  getFilteredRowModel: getFilteredRowModel(),
                  getPaginationRowModel: getPaginationRowModel(),
                  getRowId: (row) => row.id.toString(),
               })
            ```
            
            ### Rendering
            Always use `flexRender` — never render cells directly:
            ```tsx
            <table>
              <thead>
                {table.getHeaderGroups().map(headerGroup => (
                  <tr key={headerGroup.id}>
                    {headerGroup.headers.map(header => (
                      <th key={header.id}>
                        {flexRender(header.column.columnDef.header, header.getContext())}
                      </th>
                    ))}
                  </tr>
                ))}
              </thead>
              <tbody>
                {table.getRowModel().rows.map(row => (
                  <tr key={row.id}>
                    {row.getVisibleCells().map(cell => (
                      <td key={cell.id}>
                        {flexRender(cell.column.columnDef.cell, cell.getContext())}
                      </td>
                    ))}
                  </tr>
                ))}
              </tbody>
            </table>
            ```
            
            ### Sorting
            ```ts
            // Enable in column def
            columnHelper.accessor('name', {
              header: ({ column }) => (
                <button onClick={column.getToggleSortingHandler()}>
                  Name {column.getIsSorted() === 'asc' ? '↑' : '↓'}
                </button>
              ),
            })
            
            // Add to table instance
            getSortedRowModel: getSortedRowModel(),
            ```
            
            ### Filtering
            ```ts
            // Global filter
            <input
              value={globalFilter}
              onChange={e => setGlobalFilter(e.target.value)}
            />
            
            // Table instance
            state: { globalFilter },
            onGlobalFilterChange: setGlobalFilter,
            getFilteredRowModel: getFilteredRowModel(),
            ```
            
            ### Pagination
            ```tsx
            // Table instance
            getPaginationRowModel: getPaginationRowModel(),
            initialState: { pagination: { pageSize: 10 } }
            
            
            ### Row Selection
            Use controlled row selection state for bulk actions:
            ```ts
            const [rowSelection, setRowSelection] = useState({})
            
            const table = useReactTable({
              data,
              columns,
              state: { rowSelection },
              onRowSelectionChange: setRowSelection,
              enableRowSelection: true,
            })
            ```
           
            
            ### Controlled State
            Prefer controlled table state for sorting, filtering, pagination, and row selection:
            ```ts
            const [sorting, setSorting] = useState<SortingState>([])
            
            const table = useReactTable({
              data,
              columns,
              state: { sorting },
              onSortingChange: setSorting,
              getSortedRowModel: getSortedRowModel(),
            })
            ```
            
            
            // Controls
            <button onClick={() => table.previousPage()} disabled={!table.getCanPreviousPage()}>Prev</button>
            <button onClick={() => table.nextPage()} disabled={!table.getCanNextPage()}>Next</button>
            <span>{table.getState().pagination.pageIndex + 1} of {table.getPageCount()}</span>
            ```
            
            ### ALWAYS DO
            - Always define columns outside the component or wrap in `useMemo` — prevents recreation on every render
            - Always use `row.original` to access the raw data object in cell renderers
            - Always use `flexRender` for both header and cell rendering
            - Always handle empty state: guard when `data.length === 0`
            - Keep table logic in a custom hook (`useUsersTable`) — don't bloat the component
            - Always provide `getRowId` when rows have stable backend IDs — avoids index-based row identity bugs
            - Memoize derived table data with `useMemo` when transforming/filtering outside the table
            - Use virtualization (`@tanstack/react-virtual`) for very large datasets instead of rendering all rows
            - Always handle loading, empty, and error states explicitly around the table UI
            
            ### NEVER DO
            - Never use the old `react-table` v7 package — use `@tanstack/react-table`
            - Prefer `columnHelper.accessor()` over raw column objects for full TypeScript inference
            - Never skip `getCoreRowModel()` — it's always required
            - Never recreate column definitions inside the component without `useMemo`
            - Never access `cell.value` — use `cell.getValue()` in v8
            """;
}

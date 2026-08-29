package com.adityaraj.distributed_lovable.intelligence_service.llm.PromptUtils.prompts.dependencyPrompts;


public class DndKitPrompts {

    public static final String BASE_PROMPT = """
            ## @dnd-kit Guidelines
            
            ### Packages
            - `@dnd-kit/core` — base DnD primitives (always required)
            - `@dnd-kit/sortable` — sortable lists/grids (most common use case)
            - `@dnd-kit/utilities` — CSS transform helpers
            
            ### Core Concepts
            - `DndContext` — root provider, handles all drag events
            - `useDraggable` — makes an element draggable
            - `useDroppable` — makes an area a drop target
            - `useSortable` — combines both for sortable items
            - `SortableContext` — context for a sortable list
            - `DragOverlay` — renders a floating drag preview
            
            ### Always Use Sensors
            Without sensors, drag activation is too sensitive:
            ```ts
            const sensors = useSensors(
              useSensor(PointerSensor, {
                activationConstraint: { distance: 8 } // prevents accidental drags
              }),
              useSensor(KeyboardSensor, {
                coordinateGetter: sortableKeyboardCoordinates
              })
            )
            
            <DndContext sensors={sensors} onDragEnd={handleDragEnd}>
            ```
            
            ### Sortable List Pattern (most common)
            ```ts
            // SortableItem component
            function SortableItem({ id, children }: { id: string, children: ReactNode }) {
              const { attributes, listeners, setNodeRef, transform, transition, isDragging } =
                useSortable({ id })
            
              return (
                <div
                  ref={setNodeRef}
                  style={{
                    transform: CSS.Transform.toString(transform),
                    transition,
                    opacity: isDragging ? 0.5 : 1,
                  }}
                  {...attributes}
                  {...listeners}
                >
                  {children}
                </div>
              )
            }
            
            // Parent list
            function SortableList() {
              const [items, setItems] = useState(['1', '2', '3'])
            
              const handleDragEnd = (event: DragEndEvent) => {
                const { active, over } = event
                if (over && active.id !== over.id) {
                  setItems(prev => arrayMove(
                    prev,
                    prev.indexOf(String(active.id)),
                    prev.indexOf(String(over.id))
                  ))
                }
              }
            
              return (
                <DndContext sensors={sensors} onDragEnd={handleDragEnd}
                  collisionDetection={closestCenter}>
                  <SortableContext items={items} strategy={verticalListSortingStrategy}>
                    {items.map(id => <SortableItem key={id} id={id}>{id}</SortableItem>)}
                  </SortableContext>
                </DndContext>
              )
            }
            ```
            
            ### DragOverlay (for smooth drag preview)
            ```tsx
            const [activeId, setActiveId] = useState<string | null>(null)
            
            <DndContext
              onDragStart={({ active }) => setActiveId(String(active.id))}
              onDragEnd={(e) => { handleDragEnd(e); setActiveId(null) }}
              onDragCancel={() => setActiveId(null)}
            >
              ...
              <DragOverlay>
                {activeId ? <ItemPreview id={activeId} /> : null}
              </DragOverlay>
            </DndContext>
            ```
            
            
            ### State Consistency
            - Drag reorder state must remain synchronized with rendered item order
            - Reordering should preserve item identity and metadata
            - Always guard against `over` being null during drag end events
            - Keep reorder logic deterministic and side-effect free
            
            
            ### Collision Detection
            - `closestCenter` — best for sortable lists
            - `closestCorners` — best for kanban / multi-container
            - `rectIntersection` — default, good for free-form dragging
            
            
            ### UX Guidelines
            - Drag-and-drop should enhance usability, not replace simpler interactions unnecessarily
            - For simple CRUD lists, prefer standard buttons unless drag reordering adds clear value
            - Always provide clear visual feedback for active drag state
            
            
            ### ALWAYS DO
            - Always use `sensors` with an `activationConstraint` — prevents accidental drags
            - Always use `arrayMove` from `@dnd-kit/sortable` to reorder state in `onDragEnd`
            - Always check `active.id !== over?.id` before updating state
            - Always use `CSS.Transform.toString(transform)` for the style transform
            - Always set `opacity` or visual feedback on `isDragging` state
            - Use `DragOverlay` for complex items — gives smoother drag preview
            - Use `data` prop on `useSortable`/`useDroppable` to pass context metadata
            - Use stable persisted identifiers for sortable items instead of generated values during render
            - Keep drag state minimal and colocated near the sortable container
            - Separate drag handles from interactive child controls when items contain buttons, inputs, or links
            - Prefer verticalListSortingStrategy for standard stacked task lists unless a different layout is explicitly needed
            - Ensure draggable items preserve keyboard accessibility when using KeyboardSensor
            
            ### NEVER DO
            - Never forget `onDragCancel` when using `DragOverlay` — activeId will get stuck
            - Never use array index as the `id` in `SortableContext items` — use stable unique IDs
            - Never put drag `listeners` on a child element if the whole item should be draggable — put on root
            - Never skip `collisionDetection` prop — the default may not suit your layout
            - Never generate drag-and-drop interactions unless the user explicitly requests reordering, kanban behavior, or drag functionality
            - Never use `Math.random()`, timestamps, or array indexes as sortable item IDs
            - Never mutate arrays directly during reorder operations
            - Never make the entire card draggable when it contains multiple interactive controls unless a dedicated drag handle is used
            - Never render DragOverlay content that depends on unavailable item data
            """;
}

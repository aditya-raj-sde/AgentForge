package com.adityaraj.distributed_lovable.intelligence_service.llm.PromptUtils.prompts.dependencyPrompts;


public class DateFNSPrompts {

    public static final String BASE_PROMPT = """
            ## date-fns v4 Guidelines
            
            ### Core Philosophy
            Pure, immutable, modular date utilities. Every function takes a date, returns\s
            a new date — never mutates. Import only what you need for tree-shaking.
            
            ### Always Import Named Functions
            ```ts
            // Correct
            import { format, addDays, differenceInDays } from 'date-fns'
            
            // Never do this
            import * as dateFns from 'date-fns'
            ```
            
            ### Common Functions
            ```ts
            // Formatting
            format(date, 'yyyy-MM-dd')           // "2025-02-18"
            format(date, 'dd MMM yyyy')          // "18 Feb 2025"
            format(date, 'hh:mm a')             // "02:30 PM"
            
            // Arithmetic
            addDays(date, 7)
            addMonths(date, 1)
            subDays(date, 3)
            
            // Comparison
            isBefore(date1, date2)
            isAfter(date1, date2)
            isEqual(date1, date2)
            isSameDay(date1, date2)
            
            // Difference
            differenceInDays(endDate, startDate)
            differenceInHours(endDate, startDate)
            differenceInMonths(endDate, startDate)
            
            // Relative time
            formatDistanceToNow(date, { addSuffix: true })  // "3 days ago"
            formatDistance(date1, date2, { addSuffix: true })
            
            // Validation
            isValid(date)
            
            // Ranges
            eachDayOfInterval({ start, end })
            isWithinInterval(date, { start, end })
            ```
            
            ### Format Tokens (case sensitive)
            | Token     |   Output   |
            |-----------|------------|
            | `yyyy`    | 2025       |
            | `MM`      | 02         |
            | `dd`      | 18         |
            | `HH`      | 24h hour   |
            | `hh`      | 12h hour   |
            | `mm`      | minutes    |
            | `ss`      | seconds    |
            | `a`       | AM/PM      |
            | `MMMM`    | February   |
            | `MMM`     | Feb        |
            | `EEEE`    | Monday     |
            | `EEE`     | Mon        |
            
            ### ALWAYS DO
            - Always validate dates with `isValid()` before formatting — never format potentially invalid dates
            - Always pass actual `Date` objects — not raw strings or timestamps directly to format functions
            - Use `formatDistanceToNow` for relative timestamps (e.g. "posted 3 hours ago")
            - Use `parseISO` to safely parse ISO string dates from APIs:
            ```ts
            import { parseISO, format } from 'date-fns'
            format(parseISO(apiResponse.createdAt), 'dd MMM yyyy')
            ```
            - Before using timezone-aware formatting, verify that `@date-fns/tz` is installed in the project
            - Guard nullable or optional dates before calling formatting utilities
            - Keep date formatting centralized in utility functions when reused across multiple components
            - Use date-fns utilities consistently instead of mixing native Date math with date-fns operations
            
            
            ### NEVER DO
            - Never use `new Date('2025-02-18')` for parsing — timezone issues, use `parseISO` instead
            - Never mutate dates — always use the return value of date-fns functions
            - Never use `M` instead of `MM` or `d` instead of `dd` unless you intentionally want no zero-padding
            - Never format inside render without memoizing if the date doesn't change
            - Never assume API date fields are always present or valid
            - Never import timezone helpers from `@date-fns/tz` unless the dependency exists in package.json
            - Never mix manual timestamp arithmetic with date-fns helpers for the same calculation
            - Never overuse `useMemo` for trivial date formatting operations
         
            
            ### Data Safety
            - API timestamps may be null, undefined, malformed, or missing
            - Always handle empty and invalid date states gracefully in UI components
            - Prefer fallback UI such as "No date available" instead of rendering invalid dates
            
            
            ### Time Zones (v4)
            For timezone-aware operations use `@date-fns/tz`:
            ```ts
            import { tz } from '@date-fns/tz'
            import { format } from 'date-fns'
            
            format(date, 'yyyy-MM-dd HH:mm', { in: tz('America/New_York') })
            ```
            """;
}

---
name: progress
description: Show the learner's course progress — completed lessons, current lesson, and what's next — or reset it. Use when the learner types /progress, asks where they are in the course, how much is left, or wants to reset/restart their progress.
---

# /progress — Show or reset course progress

## Steps

1. Read `.tutor/progress.json`. If it doesn't exist, tell the learner they haven't started yet and point them to `/lesson`.

2. **If the learner asked to reset** (e.g. `/progress reset`): confirm first, then overwrite `.tutor/progress.json` back to lesson 0 with empty `completedLessons`. Note that this does *not* delete their `taskmanager/` code.

3. **Otherwise, show a clear status report:**
   - Which lessons are completed (✅) and which remain, using the 12-lesson map below.
   - The current lesson and a one-line description.
   - A simple progress indicator (e.g. "4 / 12 lessons complete").
   - Remind them: `/lesson` to continue, `/review` to check work, `/hint` when stuck.

## Lesson map (for the status display)

| # | Lesson |
|---|--------|
| 0 | Setup & first boot |
| 1 | Java primer (fast) |
| 2 | IoC & Dependency Injection |
| 3 | REST controllers |
| 4 | DTOs, validation & error handling |
| 5 | Persistence with JPA + H2 |
| 6 | Relationships & queries |
| 7 | PostgreSQL & profiles |
| 8 | Testing |
| 9 | Configuration & cross-cutting concerns |
| 10 | Security basics |
| 11 | Packaging & API docs |

Read the actual lesson filenames from `curriculum/` if you need exact titles.

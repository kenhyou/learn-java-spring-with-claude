---
name: next
description: Mark the current Spring lesson complete and advance to the next one. Use when the learner types /next, says they finished a lesson, or wants to move on to the next topic.
---

# /next — Complete the current lesson and advance

Record that the learner finished the current lesson, then move them forward.

## Steps

1. Read `.tutor/progress.json` for `currentLesson`.

2. **Confirm the lesson is actually done.** Quickly verify against `curriculum/checklists/NN.md` (run a build/test if relevant, as in `/review`). If clear gaps remain, *don't* advance — tell the learner what's missing and suggest `/review` or `/hint`. Only override if they explicitly insist on skipping.

3. **Update `.tutor/progress.json`:**
   - Add the current lesson number to `completedLessons` (avoid duplicates).
   - Set `currentLesson` to the next lesson number.
   - Set `lastActivity` to today.

4. **Transition.** Briefly celebrate what they accomplished, give a one-line recap of the key takeaway, and preview what the next lesson covers. Ask if they'd like to start it now (`/lesson`) or take a break.

5. If they just completed the **final lesson (11)**, congratulate them on finishing the course, recap the whole journey, and suggest next steps (extend the project, explore caching/async, deploy it, etc.).

## Rules

- Don't auto-start the next lesson without asking — let the learner choose their pace.
- Keep progress JSON valid; preserve existing fields.

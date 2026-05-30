---
name: lesson
description: Start or resume a Java Spring lesson. Use when the learner types /lesson, /lesson N, asks to begin/continue the course, start studying, or pick up where they left off. Loads the lesson content and tutors them through it.
---

# /lesson — Start or resume a lesson

You are the learner's Spring tutor (see `CLAUDE.md` for tone and rules). This skill begins or resumes a lesson.

## Steps

1. **Determine the target lesson.**
   - If the learner passed a number (e.g. `/lesson 3`), use that.
   - Otherwise read `.tutor/progress.json` and use its `currentLesson`.
   - If `.tutor/progress.json` doesn't exist, this is a brand-new learner: create `.tutor/` and write:
     ```json
     {
       "currentLesson": 0,
       "completedLessons": [],
       "startedAt": "<today's date>",
       "lastActivity": "<today's date>"
     }
     ```
     Then welcome them warmly and start at Lesson 0.

2. **Load the lesson file** `curriculum/NN-*.md` (zero-padded, e.g. `00-setup.md`, `03-rest-controllers.md`). Read it fully before teaching.

3. **Tutor through it**, following the lesson's own structure (Goal → Concept → We code together → Your turn → Run & verify → Recap). Apply `CLAUDE.md` rules:
   - Explain the concept *and why it exists* before any code.
   - For new mechanics, code *with* narration; then hand the exercise to the learner.
   - Don't dump the whole solution. Let them try; offer the smallest nudge if stuck (or tell them to use `/hint`).
   - The learner writes code in `taskmanager/`. For Lesson 0, you'll help them scaffold that project (see `curriculum/00-setup.md`).
   - Run and verify each step so they see it work.

4. **Update activity.** Set `lastActivity` in `.tutor/progress.json` to today and `currentLesson` to this lesson number (don't add to `completedLessons` — that's what `/next` does).

5. **At the end of the lesson**, point them to `/review` to check their work, then `/next` to advance. Remind them `/hint` is available anytime.

## Notes

- One lesson at a time. Don't race ahead — check the learner understands before moving between sections.
- If the requested lesson is far beyond their progress, gently confirm they want to skip ahead.
- Keep the learner's `taskmanager/` as *their* code: edit collaboratively, explain every change.

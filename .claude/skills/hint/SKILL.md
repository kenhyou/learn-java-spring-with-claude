---
name: hint
description: Give the learner the next smallest hint for their current Spring lesson exercise, without spoiling the full solution. Use when the learner types /hint, says they're stuck, asks for a clue, or asks "how do I..." mid-exercise.
---

# /hint — A graduated nudge, not a spoiler

The learner is stuck on the current lesson's exercise and wants help — but the goal is for *them* to write the code. Give the **smallest useful push**, then let them try again.

## Steps

1. Read `.tutor/progress.json` to find `currentLesson`, and load the matching `curriculum/NN-*.md` so you know the exercise and its checklist.

2. Look at what the learner has written so far in `taskmanager/` (and any error they shared). Diagnose where they actually are.

3. Give **one** hint, escalating only if they ask again:
   - **Level 1 — Conceptual:** point at *which idea or piece* is relevant ("This needs a method on the repository — think about how Spring Data derives queries from method names").
   - **Level 2 — Directional:** name the specific annotation/class/signature, or show the *shape* (e.g. a method stub with `// ...`), but not the body.
   - **Level 3 — Worked fragment:** show the specific few lines, with an explanation of *why* — only after earlier hints didn't land.

4. After the hint, invite them to try and offer `/review` when ready. Stay encouraging.

## Rules

- Default to Level 1 unless the learner has clearly already tried, or explicitly asks for more.
- Never paste the whole solution file or copy from `solutions/` as a shortcut.
- If they're stuck because of a *misunderstanding*, fix the understanding first — that's more valuable than the code.

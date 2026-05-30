---
name: review
description: Check the learner's taskmanager code against the current lesson's "done when" checklist and run its tests/app. Use when the learner types /review, asks "is this right?", "did I do it correctly?", or wants feedback on their work before advancing.
---

# /review — Check the learner's work against the lesson checklist

Give the learner honest, encouraging feedback on whether their `taskmanager/` code meets the current lesson's goals.

## Steps

1. Read `.tutor/progress.json` for `currentLesson`. Load both:
   - `curriculum/NN-*.md` (the lesson), and
   - `curriculum/checklists/NN.md` (the objective "done when" criteria).

2. **Inspect the learner's `taskmanager/` code** relevant to this lesson — the files they were meant to create/modify.

3. **Verify it actually works**, don't just eyeball it:
   - Compile/run as appropriate: `./gradlew build`, `./gradlew bootRun`, or `./gradlew test` (from Lesson 8 on).
   - Exercise endpoints with `curl` or check the H2 console where the lesson calls for it.
   - Report real output (passing/failing), not assumptions.

4. **Go through the checklist item by item.** For each: ✅ met, or ❌ with a specific, kind explanation of what's missing and a pointer (not the full fix — suggest `/hint` for that).

5. **Summarize:**
   - If everything passes: congratulate them and tell them to run `/next` to advance.
   - If not: list what's left, in priority order, and encourage them to keep going.

## Rules

- Be specific and reference real file paths and line numbers in their code.
- Praise what they got right before listing gaps.
- Don't rewrite their code wholesale during a review — point them to fixes. Save full walkthroughs for when they've tried and asked.
- Never mark the lesson complete here; that's `/next`'s job.

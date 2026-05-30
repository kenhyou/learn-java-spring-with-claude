# Learn Java Spring with Claude

A hands-on, project-driven course where **Claude Code is your tutor**. You'll build a real **Task Manager REST API** with Spring Boot, one lesson at a time — Claude explains each concept, you write the code, and Claude reviews your work and nudges you when you're stuck.

> **Who this is for:** programmers who already code in *some* language (Python, JavaScript, Go, C#, …) but are **new to Java and Spring**. There's a fast Java primer in Lesson 1; you don't need prior Java.

---

## What you'll build

A **Task / Todo Manager REST API** that grows across 12 lessons — from a "hello world" boot all the way to a tested, secured, documented service backed by PostgreSQL.

| Lessons | You'll learn |
|---------|--------------|
| 0–1 | Environment setup, project anatomy, a fast Java primer |
| 2–4 | Dependency injection, REST controllers, DTOs, validation, error handling |
| 5–7 | Persistence with JPA (H2), entity relationships, pagination, PostgreSQL |
| 8–11 | Testing, configuration, security basics, packaging & API docs |

---

## Prerequisites

1. **A JDK (Java 21 LTS).** Pick one for your OS:
   - **macOS (Homebrew):** `brew install --cask temurin@21`
   - **macOS / Linux (SDKMAN):** `curl -s "https://get.sdkman.io" | bash` then `sdk install java 21-tem`
   - **Linux (Debian/Ubuntu):** `sudo apt install temurin-21-jdk` (after adding the [Adoptium repo](https://adoptium.net/installation/linux/))
   - **Windows (winget):** `winget install EclipseAdoptium.Temurin.21.JDK`

   Verify: `java -version` and `javac -version` should both report **21**.

2. **[Claude Code](https://claude.com/claude-code)** — the CLI/IDE tutor that runs the lessons.

3. **(Later, Lesson 7) Docker** — to run PostgreSQL. Not needed for Lessons 0–6.

> You do **not** need to install Gradle — the project uses the committed Gradle wrapper (`./gradlew`).

---

## Quickstart

```bash
# 1. Clone
git clone <this-repo-url> learn-java-spring
cd learn-java-spring

# 2. Open it in Claude Code
claude

# 3. Start the first lesson
/lesson
```

That's it. `/lesson` starts you at Lesson 0 (setup), or resumes wherever you left off.

---

## Tutor commands

Claude Code provides these as slash commands inside this repo:

| Command | What it does |
|---------|--------------|
| `/lesson [n]` | Start or resume a lesson (defaults to your current one). |
| `/hint` | Get the *next smallest* hint for the current exercise — no spoilers. |
| `/review` | Have Claude check your code against the lesson's "done when" checklist (and run tests). |
| `/next` | Mark the current lesson complete and advance. |
| `/progress` | See what you've completed and what's next (or reset). |

---

## How it works

- You build your project in the **`taskmanager/`** folder (created in Lesson 0). It's gitignored so the course template stays clean — fork the repo if you want to commit your own progress.
- Lesson content lives in **`curriculum/`**. Read along, or let Claude walk you through it.
- Stuck or want to compare? Each lesson from 3 onward has a **verified reference snapshot** in **`solutions/lesson-NN/`** — a complete, buildable version of the project at the end of that lesson.
- Your progress is tracked locally in **`.tutor/progress.json`** (gitignored).

---

## Tech stack

- **Java 21 (LTS)** · **Spring Boot 3.x** · **Gradle** (wrapper)
- **H2** (in-memory, early lessons) → **PostgreSQL** (later)
- **JUnit 5** · **Spring Boot Test** · **MockMvc**

---

## License

[MIT](LICENSE) — free to use, fork, and adapt. Happy learning! 🌱

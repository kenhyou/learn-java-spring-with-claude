# Lesson 0 — Setup & First Boot

## Goal

Get a working Java + Spring Boot toolchain, scaffold the **Task Manager** project, and watch it boot. By the end you'll have an app that starts an embedded web server and answers a request.

---

## Concept — what are we even installing?

If you come from Python or Node, the Java toolchain has a few unfamiliar pieces. Here's the mental model:

- **JVM (Java Virtual Machine)** — runs compiled Java. Your code is compiled to *bytecode*, and the JVM executes it. "Write once, run anywhere" lives here.
- **JDK (Java Development Kit)** — the JVM **plus** the compiler (`javac`) and tools. You need the *JDK* to build, not just the JRE (runtime only). We use **Java 21**, a Long-Term-Support release.
- **Gradle** — the build tool (like `npm`/`pip` + a task runner). It downloads dependencies, compiles, tests, and packages your app. We use the **Gradle wrapper** (`./gradlew`), a small script committed to the project that downloads the right Gradle version for you — so you never install Gradle globally.
- **Spring Boot** — a framework that makes Spring apps "just run": it auto-configures sensible defaults and bundles an **embedded web server** (Tomcat) so you launch your app with a plain `main()` method, no separate server to install.

> **Why Spring Boot and not plain Spring?** Classic Spring needed lots of XML and manual server setup. Spring Boot replaces that with convention-over-configuration. Almost all modern Spring is Spring Boot.

---

## We code together

### 1. Install a JDK 21

Pick the line for your OS (see the README for all options):

```bash
# macOS (Homebrew)
brew install --cask temurin@21

# macOS / Linux (SDKMAN)
sdk install java 21-tem

# Windows (winget)
winget install EclipseAdoptium.Temurin.21.JDK
```

Verify — **both** should print a version starting with `21`:

```bash
java -version
javac -version
```

> If `javac` is missing but `java` works, you installed a JRE, not a JDK. Reinstall the JDK.

### 2. Create your project from the included starter

This course pins **Spring Boot 3.5.x** (the mature 3.x line) so everyone — and every reference solution — is on the same, verified setup. The repo ships a ready-made `starter/` skeleton for exactly this. Copy it to `taskmanager/`, your working folder:

```bash
cp -r starter taskmanager
```

That's your project. It already declares the dependencies we'll use:
- **web** — Spring MVC + embedded Tomcat (build REST APIs).
- **validation** — Bean Validation (`@Valid`) — used from Lesson 4.
- **data-jpa** — Spring Data JPA for the database — used from Lesson 5.
- **h2** — an in-memory database — used from Lesson 5.
- **devtools** — auto-restart on code changes during development.

> The DB dependencies sit idle until Lesson 5 — included now so we don't re-scaffold later.

#### How that starter was made (and how you'd do it for real)

In real projects you generate a Spring Boot project at **[start.spring.io](https://start.spring.io)** (the "Spring Initializr") — choose Gradle, Java, your Boot version, and tick the dependencies above. It's worth visiting the site once to see the options.

> **Heads-up:** Initializr defaults to the newest Spring Boot (4.x at the time of writing). This course deliberately uses **3.5.x** for its larger pool of beginner-friendly tutorials, so we hand you the pinned `starter/` rather than generating live. If you ever generate your own, just confirm the Boot version matches what your guides expect.

### 3. Tour the generated project

```
taskmanager/
├── build.gradle                      # dependencies & build config
├── settings.gradle                   # project name
├── gradlew, gradlew.bat              # the Gradle wrapper scripts
├── gradle/wrapper/                   # pins the Gradle version
└── src/
    ├── main/java/com/example/taskmanager/
    │   └── TaskmanagerApplication.java   # the entry point
    ├── main/resources/
    │   ├── application.properties        # app configuration
    │   ├── static/                       # static files
    │   └── templates/                    # view templates
    └── test/java/com/example/taskmanager/
        └── TaskmanagerApplicationTests.java
```

Open `TaskmanagerApplication.java`:

```java
package com.example.taskmanager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class TaskmanagerApplication {
    public static void main(String[] args) {
        SpringApplication.run(TaskmanagerApplication.class, args);
    }
}
```

- `@SpringBootApplication` is the master annotation — it turns on auto-configuration, component scanning (finds your classes), and marks this as the config root.
- `SpringApplication.run(...)` boots the whole thing: starts the Spring container and the embedded Tomcat server.

### 4. Boot it

From inside `taskmanager/`:

```bash
./gradlew bootRun
```

The first run downloads Gradle and dependencies — give it a minute. When you see something like `Started TaskmanagerApplication in 1.simple seconds` and `Tomcat started on port 8080`, it's alive. Stop it with `Ctrl+C`.

> On Windows use `gradlew.bat bootRun` (or `.\gradlew bootRun` in PowerShell).

---

## Your turn

The app boots, but it doesn't answer any requests yet. Add a tiny health-check endpoint so you can *see* it respond.

Create `src/main/java/com/example/taskmanager/HelloController.java`:

1. Annotate the class with `@RestController`.
2. Add a method that handles `GET /` and returns a `String` like `"Task Manager is running 🚀"`.
3. Use `@GetMapping("/")` on the method.

Try it yourself first — this is your first taste of a controller (Lesson 3 covers them properly). Use `/hint` if you'd like a nudge.

---

## Run & verify

With the app running (`./gradlew bootRun`), in another terminal:

```bash
curl http://localhost:8080/
# → Task Manager is running 🚀
```

Or open <http://localhost:8080/> in a browser.

---

## Recap

- **JDK 21** compiles & runs Java; **Gradle wrapper** builds the project; **Spring Boot** auto-configures and embeds the server.
- `@SpringBootApplication` + `main()` boot the app; `./gradlew bootRun` runs it.
- A `@RestController` with `@GetMapping` answers HTTP requests.

### Done when
- [ ] `java -version` and `javac -version` both report 21.
- [ ] `taskmanager/` exists with the Spring Boot structure.
- [ ] `./gradlew bootRun` starts the app on port 8080.
- [ ] `curl localhost:8080/` returns your health-check message.

Run `/review` to check, then `/next` to move on to the Java primer.

---

## Going deeper (optional)
- [Spring Boot reference — Getting Started](https://docs.spring.io/spring-boot/index.html)
- [Spring Initializr](https://start.spring.io)
- [Gradle wrapper docs](https://docs.gradle.org/current/userguide/gradle_wrapper.html)

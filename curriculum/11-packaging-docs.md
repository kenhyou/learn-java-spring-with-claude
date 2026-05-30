# Lesson 11 — Packaging & API Docs

## Goal

Ship it. You'll build a runnable **executable JAR**, run it as a standalone process with environment-based config, optionally containerize it with **Docker**, and add interactive **API documentation** (OpenAPI / Swagger UI) so others can explore your endpoints. This is the finish line of the course.

---

## Concept

### The executable ("fat") JAR

Spring Boot packages your app — code, dependencies, and an embedded Tomcat — into **one runnable JAR**. No external server needed: `java -jar app.jar` and it runs. The Gradle `bootJar` task (part of `build`) produces it in `build/libs/`.

### Configuration in production

You don't recompile to change settings between environments. Supply config at launch via:
- **Environment variables:** `SPRING_PROFILES_ACTIVE=prod`, `DB_PASSWORD=...`
- **Command-line args:** `--server.port=9000`

This is why we externalized config in Lesson 7 — the same artifact runs anywhere.

### Containerization (optional)

A **Docker image** bundles the JRE + your JAR so the app runs identically on any machine or cloud. Spring Boot can even build an optimized image for you (`bootBuildImage`) without writing a Dockerfile.

### API documentation with OpenAPI / Swagger

**OpenAPI** is a standard description of your REST API. **springdoc-openapi** generates it automatically from your controllers and serves an interactive **Swagger UI** where anyone can read and *try* your endpoints in the browser.

---

## We code together

### 1. Build the executable JAR

```bash
./gradlew bootJar          # (or ./gradlew build, which includes it + tests)
ls build/libs/             # → taskmanager-0.0.1-SNAPSHOT.jar
```

Run it directly — no Gradle, no IDE:

```bash
java -jar build/libs/taskmanager-0.0.1-SNAPSHOT.jar
```

Override config at launch:

```bash
java -jar build/libs/taskmanager-0.0.1-SNAPSHOT.jar --server.port=9000
# app now serves on :9000
SPRING_PROFILES_ACTIVE=dev java -jar build/libs/taskmanager-0.0.1-SNAPSHOT.jar
```

### 2. Add interactive API docs

`build.gradle`:

```groovy
implementation 'org.springdoc:springdoc-openapi-starter-webmvc-ui:2.8.5'
```

Restart the app. Two new endpoints appear automatically:
- **`/v3/api-docs`** — the raw OpenAPI JSON.
- **`/swagger-ui.html`** — the interactive UI.

> If Spring Security is on (Lesson 10), permit the docs paths in your `SecurityFilterChain`:
> ```java
> .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
> ```

Annotate for richer docs (optional but nice):

```java
@Operation(summary = "Create a task")
@PostMapping
public ResponseEntity<TaskResponse> create(@Valid @RequestBody CreateTaskRequest req) { ... }
```

And add API-wide metadata:

```java
@OpenAPIDefinition(info = @Info(title = "Task Manager API", version = "1.0",
        description = "A learning project built with Spring Boot"))
@SpringBootApplication
public class TaskmanagerApplication { ... }
```

### 3. (Optional) Build a Docker image

No Dockerfile required:

```bash
./gradlew bootBuildImage --imageName=taskmanager:1.0
docker run -p 8080:8080 -e SPRING_PROFILES_ACTIVE=dev taskmanager:1.0
```

---

## Run & verify

```bash
# build + run the jar
./gradlew build
java -jar build/libs/taskmanager-*.jar
```

- Open **<http://localhost:8080/swagger-ui.html>** — you should see every endpoint, models, and a "Try it out" button. Create a task right from the browser.
- Fetch the spec: `curl localhost:8080/v3/api-docs | jq .` (valid OpenAPI JSON).
- Confirm `--server.port=9000` and `SPRING_PROFILES_ACTIVE` overrides work on the JAR.

---

## Your turn

1. Build the JAR and run it standalone; prove a config override works via both an env var and a `--flag`.
2. Add `@Operation`/`@Schema` annotations to at least the create and list endpoints, and confirm the descriptions show in Swagger UI.
3. If you did Lesson 10, permit the Swagger/OpenAPI paths in security and confirm the UI loads while `/api/**` stays protected.
4. **Stretch:** build and run the Docker image.

`/hint` if the docs don't appear or security blocks them.

---

## Recap

- `bootJar` produces a single **executable JAR** with an embedded server — `java -jar` and go.
- Configure per environment at launch with **env vars** and **`--args`**; one artifact, many environments.
- **springdoc-openapi** auto-generates an OpenAPI spec and **Swagger UI** from your controllers.
- Optionally **containerize** with `bootBuildImage` for identical runs anywhere.

### Done when
- [ ] `./gradlew bootJar` produces a runnable JAR; `java -jar ...` starts the app.
- [ ] Config overrides work via env var and command-line arg on the JAR.
- [ ] Swagger UI loads at `/swagger-ui.html` and `/v3/api-docs` returns valid OpenAPI JSON.
- [ ] (If applicable) docs paths are permitted while the API stays secured.

Run `/review`, then `/next`. Reference: `solutions/lesson-11/`.

---

## 🎉 You finished the course!

You built a complete, layered, tested, secured, documented Spring Boot REST API — from an empty folder to a deployable artifact. Where to go next:

- Swap in the full **JWT** auth flow from Lesson 10's stretch goal.
- Add **caching** (`@Cacheable`), **async** (`@Async`), or **scheduled** jobs (`@Scheduled`).
- Write tests with **Testcontainers** against real PostgreSQL.
- **Deploy** the JAR or image to a cloud platform.

Run `/next` one last time to mark the course complete, and `/progress` to see your full journey. Well done! 🌱

---

## Going deeper (optional)
- [Spring Boot — Executable JARs](https://docs.spring.io/spring-boot/reference/using/build-systems.html)
- [Container images with `bootBuildImage`](https://docs.spring.io/spring-boot/reference/packaging/container-images/index.html)
- [springdoc-openapi](https://springdoc.org/)

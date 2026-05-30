# Lesson 4 — DTOs, Validation & Error Handling

## Goal

Make the API robust and professional: separate your **API shape** from your internal model using **DTOs**, validate incoming data declaratively with **Bean Validation**, and return clean, consistent error responses with a central **exception handler**.

---

## Concept

### Why DTOs (Data Transfer Objects)?

So far the controller accepts and returns your `Task` model directly. That's convenient but leaky:

- Clients could set fields they shouldn't (like `id` or, later, internal flags).
- Your API contract becomes welded to your database schema — you can't evolve one without breaking the other.

A **DTO** is a small object that defines exactly what crosses the API boundary:

- **Request DTO** — what a client may send (e.g. `title`, `description` — *not* `id` or `done` on create).
- **Response DTO** — what you choose to expose back.

Records are perfect for DTOs — immutable and concise.

### Bean Validation — declarative input checks

Instead of hand-writing `if (title == null) ...`, you annotate the DTO and let Spring validate it:

```java
public record CreateTaskRequest(
    @NotBlank String title,
    @Size(max = 1000) String description
) {}
```

Common constraints: `@NotNull`, `@NotBlank` (non-empty string), `@Size`, `@Min`/`@Max`, `@Email`, `@Positive`. Add `@Valid` on the controller parameter and Spring validates before your method runs — failing fast with a 400.

### Centralized error handling

When validation fails or a task isn't found, we want a **consistent JSON error body**, not a stack trace. `@RestControllerAdvice` defines handlers that apply across all controllers:

- `@ExceptionHandler(MethodArgumentNotValidException.class)` — catches validation failures → 400 with field errors.
- A custom `TaskNotFoundException` → 404.

This keeps controllers clean (they just throw) and error formatting in one place.

---

## We code together

### 1. Request & response DTOs

`dto/CreateTaskRequest.java`:

```java
package com.example.taskmanager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateTaskRequest(
    @NotBlank(message = "title is required")
    String title,

    @Size(max = 1000, message = "description must be at most 1000 characters")
    String description
) {}
```

`dto/UpdateTaskRequest.java`:

```java
package com.example.taskmanager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateTaskRequest(
    @NotBlank String title,
    @Size(max = 1000) String description,
    boolean done
) {}
```

`dto/TaskResponse.java`:

```java
package com.example.taskmanager.dto;

import com.example.taskmanager.model.Task;

public record TaskResponse(Long id, String title, String description, boolean done) {
    public static TaskResponse from(Task t) {
        return new TaskResponse(t.getId(), t.getTitle(), t.getDescription(), t.isDone());
    }
}
```

> `from(...)` is a small mapper. In bigger projects you might use MapStruct; for now a static factory is clear and dependency-free.

### 2. A custom not-found exception

`exception/TaskNotFoundException.java`:

```java
package com.example.taskmanager.exception;

public class TaskNotFoundException extends RuntimeException {
    public TaskNotFoundException(Long id) {
        super("Task not found: " + id);
    }
}
```

### 3. The global exception handler

`exception/GlobalExceptionHandler.java`:

```java
package com.example.taskmanager.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(TaskNotFoundException.class)
    public ProblemDetail handleNotFound(TaskNotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
            HttpStatus.BAD_REQUEST, "Validation failed");
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
            .forEach(fe -> errors.put(fe.getField(), fe.getDefaultMessage()));
        pd.setProperty("errors", errors);
        return pd;
    }
}
```

> `ProblemDetail` is Spring's built-in RFC 9457 error format — a standardized JSON error body. Using it gives consistent, machine-readable errors for free.

### 4. Update the service & controller to use DTOs

Add a convenience to the service (keep the in-memory store from Lesson 3) so the controller can throw cleanly:

```java
public Task getOrThrow(Long id) {
    return findById(id).orElseThrow(() -> new TaskNotFoundException(id));
}
```

Rework the controller to accept request DTOs (validated) and return response DTOs:

```java
@PostMapping
public ResponseEntity<TaskResponse> create(@Valid @RequestBody CreateTaskRequest req) {
    Task created = service.create(new Task(null, req.title(), req.description(), false));
    URI location = URI.create("/api/tasks/" + created.getId());
    return ResponseEntity.created(location).body(TaskResponse.from(created));
}

@GetMapping("/{id}")
public TaskResponse getOne(@PathVariable Long id) {
    return TaskResponse.from(service.getOrThrow(id));   // throws → 404 via advice
}
```

Apply the same pattern to `list()` (map each to `TaskResponse`) and `update()` (`@Valid UpdateTaskRequest`). Notice the controller no longer builds 404s by hand — it throws, and the advice formats the response.

Add `import jakarta.validation.Valid;` where needed.

---

## Run & verify

```bash
./gradlew bootRun

# valid create → 201
curl -i -X POST localhost:8080/api/tasks \
  -H 'Content-Type: application/json' \
  -d '{"title":"Real task","description":"with a DTO"}'

# blank title → 400 with a structured error body
curl -i -X POST localhost:8080/api/tasks \
  -H 'Content-Type: application/json' \
  -d '{"title":"","description":"oops"}'
# → 400, body includes: "errors": { "title": "title is required" }

# missing task → 404 with ProblemDetail body
curl -i localhost:8080/api/tasks/999
```

---

## Your turn

1. Add a constraint: `description` must be at most 1000 chars (already there) — now also make `title` `@Size(min = 3, max = 200)` and verify a 2-char title is rejected with a helpful message.
2. Add a new endpoint `PATCH /api/tasks/{id}/done` that marks a task done (no body needed) and returns the updated `TaskResponse`, throwing `TaskNotFoundException` if missing.
3. Confirm the error bodies are consistent `ProblemDetail` JSON for both 400 and 404.

`/hint` if you'd like help wiring `@PatchMapping`.

---

## Recap

- **DTOs** decouple your API contract from your internal model and control exactly what's exposed/accepted.
- **Bean Validation** (`@NotBlank`, `@Size`, … + `@Valid`) checks input declaratively and fails fast.
- **`@RestControllerAdvice` + `@ExceptionHandler`** centralizes error formatting; **`ProblemDetail`** gives standardized error bodies.
- Controllers get thinner: they map DTOs and throw; the advice handles the rest.

### Done when
- [ ] Create/update accept validated request DTOs; responses use `TaskResponse`.
- [ ] Invalid input returns 400 with a structured `errors` map.
- [ ] Missing tasks return 404 via `TaskNotFoundException` + the advice (no manual `notFound()` in the controller).
- [ ] The `PATCH .../done` endpoint works.

Run `/review`, then `/next`. Reference: `solutions/lesson-04/`.

---

## Going deeper (optional)
- [Spring — Validation](https://docs.spring.io/spring-framework/reference/core/validation/beanvalidation.html)
- [Error responses with `ProblemDetail`](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-ann-rest-exceptions.html)

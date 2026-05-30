# Lesson 3 — REST Controllers

## Goal

Build a real **CRUD REST API** for tasks — create, read, update, delete — backed by in-memory storage (no database yet). You'll learn how Spring maps HTTP requests to Java methods and how to control status codes and response bodies.

> Storage is an in-memory `Map` this lesson so we can focus purely on the web layer. Lesson 5 swaps in a real database with almost no controller changes — that's the payoff of clean layering.

---

## Concept — REST and Spring MVC

A **REST API** models your domain as **resources** (here, *tasks*) addressed by URLs, manipulated with HTTP **verbs**:

| Verb | Path | Meaning | Success status |
|------|------|---------|----------------|
| `GET` | `/api/tasks` | list all tasks | 200 OK |
| `GET` | `/api/tasks/{id}` | get one task | 200 OK |
| `POST` | `/api/tasks` | create a task | 201 Created |
| `PUT` | `/api/tasks/{id}` | replace a task | 200 OK |
| `DELETE` | `/api/tasks/{id}` | delete a task | 204 No Content |

Spring MVC maps these to methods using annotations:

- `@RestController` — a controller whose return values become the HTTP **response body** (serialized to JSON automatically via Jackson).
- `@RequestMapping("/api/tasks")` on the class — a base path for all its methods.
- `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping` — map a verb + sub-path to a method.
- `@PathVariable` — bind a URL segment (`{id}`) to a parameter.
- `@RequestBody` — bind the JSON request body to a Java object.
- `@RequestParam` — bind a query parameter (`?done=true`).
- `ResponseEntity<T>` — full control over status code, headers, and body.

### JSON ↔ Java is automatic

Spring Boot includes **Jackson**. Return a `Task` object → Spring serializes it to JSON. Receive JSON with `@RequestBody Task` → Spring deserializes it into a `Task`. You rarely touch JSON by hand.

---

## We code together

We'll layer this properly: a **model** (the data), a **service** (logic + storage), and a **controller** (HTTP). The controller talks only to the service.

### 1. The model

`model/Task.java`:

```java
package com.example.taskmanager.model;

public class Task {
    private Long id;
    private String title;
    private String description;
    private boolean done;

    public Task() {}   // Jackson needs a no-arg constructor

    public Task(Long id, String title, String description, boolean done) {
        this.id = id; this.title = title; this.description = description; this.done = done;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public boolean isDone() { return done; }
    public void setDone(boolean done) { this.done = done; }
}
```

> We use a class (not a record) here because in Lesson 5 this becomes a JPA `@Entity`, which needs mutable fields and a no-arg constructor.

### 2. The service — logic + in-memory store

`service/TaskService.java` (replace the placeholder from Lesson 2):

```java
package com.example.taskmanager.service;

import com.example.taskmanager.model.Task;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class TaskService {

    private final Map<Long, Task> store = new ConcurrentHashMap<>();
    private final AtomicLong idSeq = new AtomicLong(0);

    public List<Task> findAll() {
        return new ArrayList<>(store.values());
    }

    public Optional<Task> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public Task create(Task task) {
        long id = idSeq.incrementAndGet();
        task.setId(id);
        store.put(id, task);
        return task;
    }

    public Optional<Task> update(Long id, Task updated) {
        if (!store.containsKey(id)) return Optional.empty();
        updated.setId(id);
        store.put(id, updated);
        return Optional.of(updated);
    }

    public boolean delete(Long id) {
        return store.remove(id) != null;
    }
}
```

### 3. The controller

`controller/TaskController.java`:

```java
package com.example.taskmanager.controller;

import com.example.taskmanager.model.Task;
import com.example.taskmanager.service.TaskService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    @GetMapping
    public List<Task> list() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Task> getOne(@PathVariable Long id) {
        return service.findById(id)
            .map(ResponseEntity::ok)                       // 200 + body
            .orElse(ResponseEntity.notFound().build());    // 404
    }

    @PostMapping
    public ResponseEntity<Task> create(@RequestBody Task task) {
        Task created = service.create(task);
        URI location = URI.create("/api/tasks/" + created.getId());
        return ResponseEntity.created(location).body(created);   // 201 + Location header
    }

    @PutMapping("/{id}")
    public ResponseEntity<Task> update(@PathVariable Long id, @RequestBody Task task) {
        return service.update(id, task)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.delete(id)
            ? ResponseEntity.noContent().build()           // 204
            : ResponseEntity.notFound().build();           // 404
    }
}
```

Read through `getOne` and `delete` — notice how `Optional` and `ResponseEntity` combine to express "found → 200" vs "missing → 404" cleanly.

---

## Run & verify

```bash
./gradlew bootRun
```

In another terminal:

```bash
# create
curl -i -X POST localhost:8080/api/tasks \
  -H 'Content-Type: application/json' \
  -d '{"title":"Write lesson 3","description":"REST controllers","done":false}'
# → HTTP/1.1 201, Location: /api/tasks/1, body has the created task with id

# list
curl localhost:8080/api/tasks

# get one
curl localhost:8080/api/tasks/1

# update
curl -X PUT localhost:8080/api/tasks/1 \
  -H 'Content-Type: application/json' \
  -d '{"title":"Write lesson 3","description":"done!","done":true}'

# get a missing one → 404
curl -i localhost:8080/api/tasks/999

# delete → 204
curl -i -X DELETE localhost:8080/api/tasks/1
```

---

## Your turn

Add a **filter by completion** to the list endpoint:

1. Add an optional query parameter to `list()`: `@RequestParam(required = false) Boolean done`.
2. If `done` is provided, return only matching tasks; otherwise return all. (Add a `findByDone` method to the service using a stream, or filter in the controller.)
3. Verify: `curl "localhost:8080/api/tasks?done=true"`.

Bonus: return `400 Bad Request` if someone POSTs a task with a blank title. (We'll do this *properly* with validation in Lesson 4 — for now a manual check is fine.)

`/hint` if you want a nudge.

---

## Recap

- A `@RestController` maps HTTP verbs+paths to methods; return values become JSON automatically.
- `@PathVariable`, `@RequestBody`, `@RequestParam` bind parts of the request to parameters.
- `ResponseEntity` gives precise control over status codes and headers (201 + `Location`, 404, 204).
- Layering — controller → service → store — keeps the web layer thin and swappable.

### Done when
- [ ] All five endpoints (list, get, create, update, delete) work via `curl`.
- [ ] `POST` returns 201 with a `Location` header; missing resources return 404; delete returns 204.
- [ ] `GET /api/tasks?done=true` filters correctly.

Run `/review`, then `/next`. Compare against `solutions/lesson-03/` if you'd like.

---

## Going deeper (optional)
- [Spring MVC — Annotated Controllers](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller.html)
- [`ResponseEntity` API](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/http/ResponseEntity.html)

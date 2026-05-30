# Lesson 8 — Testing

## Goal

Write automated tests at three levels — fast **unit tests** for your service, focused **slice tests** for your web layer with `MockMvc`, and an **integration test** that boots the whole app. You'll learn what to test where, and run it all with `./gradlew test`.

---

## Concept

### The testing pyramid

- **Unit tests** — test one class in isolation; fast, no Spring context. Use **Mockito** to fake collaborators (e.g. the repository) so you test only the service's logic.
- **Slice tests** — boot *part* of Spring. `@WebMvcTest` loads just the web layer (controllers + JSON + validation) with the service **mocked**, so you test request mapping, status codes, and serialization quickly.
- **Integration tests** — `@SpringBootTest` boots the full context (real service + repository + in-memory DB) to verify the pieces work together. Slower; fewer of them.

You already have JUnit 5 + Mockito + Spring Test via the `spring-boot-starter-test` dependency.

### Key tools

- **JUnit 5** — `@Test`, `assertEquals`, `assertThrows`, …
- **Mockito** — `mock(...)`, `when(...).thenReturn(...)`, `verify(...)`.
- **`@WebMvcTest`** + **`MockMvc`** — drive controllers without a real server; assert on status and JSON.
- **`@SpringBootTest`** + **`TestRestTemplate`** / `MockMvc` — full-stack tests.

> **Note (Boot 3.4+):** mocking a bean in a slice test uses `@MockitoBean` (it replaced the older `@MockBean`). We use `@MockitoBean` below.

---

## We code together

Tests live under `src/test/java/...` mirroring your main packages.

### 1. Unit test the service (no Spring)

`src/test/java/com/example/taskmanager/service/TaskServiceTest.java`:

```java
package com.example.taskmanager.service;

import com.example.taskmanager.exception.TaskNotFoundException;
import com.example.taskmanager.model.Task;
import com.example.taskmanager.repository.TaskRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class TaskServiceTest {

    private final TaskRepository repository = mock(TaskRepository.class);
    private final TaskService service = new TaskService(repository);

    @Test
    void getOrThrow_returnsTask_whenPresent() {
        Task task = new Task(1L, "Test", null, false);
        when(repository.findById(1L)).thenReturn(Optional.of(task));

        assertThat(service.getOrThrow(1L).getTitle()).isEqualTo("Test");
    }

    @Test
    void getOrThrow_throws_whenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getOrThrow(99L))
                .isInstanceOf(TaskNotFoundException.class);
    }

    @Test
    void create_assignsNullIdAndSaves() {
        Task input = new Task(123L, "New", null, false);
        when(repository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        service.create(input);

        verify(repository).save(argThat(t -> t.getId() == null));
    }
}
```

> `mock(...)` gives a fake repository whose behavior we script with `when(...)`. The service is tested in complete isolation — no database, no Spring, milliseconds to run.

### 2. Slice test the controller with MockMvc

`src/test/java/com/example/taskmanager/controller/TaskControllerTest.java`:

```java
package com.example.taskmanager.controller;

import com.example.taskmanager.exception.TaskNotFoundException;
import com.example.taskmanager.model.Task;
import com.example.taskmanager.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    TaskService service;

    @Test
    void list_returnsTasks() throws Exception {
        when(service.findAll()).thenReturn(List.of(new Task(1L, "A", null, false)));

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("A"));
    }

    @Test
    void getOne_missing_returns404() throws Exception {
        when(service.getOrThrow(99L)).thenThrow(new TaskNotFoundException(99L));

        mockMvc.perform(get("/api/tasks/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void create_blankTitle_returns400() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType("application/json")
                        .content("{\"title\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_valid_returns201() throws Exception {
        when(service.create(any())).thenReturn(new Task(1L, "Valid title", null, false));

        mockMvc.perform(post("/api/tasks")
                        .contentType("application/json")
                        .content("{\"title\":\"Valid title\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/tasks/1"));
    }
}
```

`@WebMvcTest` loads only the controller + web infrastructure (including your `GlobalExceptionHandler` and validation) — the service is a mock, so these tests are fast and focused on HTTP behavior.

### 3. Full integration test

`src/test/java/com/example/taskmanager/TaskApiIntegrationTest.java`:

```java
package com.example.taskmanager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TaskApiIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void createThenFetch_roundTrips() throws Exception {
        String body = mockMvc.perform(post("/api/tasks")
                        .contentType("application/json")
                        .content("{\"title\":\"Integration task\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        // crude id extraction for the demo
        String id = body.replaceAll(".*\"id\":(\\d+).*", "$1");

        mockMvc.perform(get("/api/tasks/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Integration task"));
    }
}
```

This boots the **real** service + repository + H2, exercising the whole stack.

---

## Run & verify

```bash
./gradlew test
```

Watch all tests pass. Open the HTML report Gradle generates:

```
build/reports/tests/test/index.html
```

Try **breaking** something on purpose (e.g. change the create status to 200) and rerun — see the test fail and read the message. That feedback loop is the point of tests.

---

## Your turn

1. Add a unit test for `service.update(...)` that verifies the title is copied onto the existing task.
2. Add a `@WebMvcTest` case for the `PATCH /api/tasks/{id}/done` endpoint (mock the service).
3. Add an integration test that creates two tasks and asserts `GET /api/tasks` returns both.
4. Make one test fail intentionally, read the output, then fix it.

`/hint` if Mockito stubbing or `jsonPath` syntax is unfamiliar.

---

## Recap

- **Unit tests** (JUnit + Mockito) isolate one class — fast, most numerous.
- **`@WebMvcTest` + MockMvc + `@MockitoBean`** test the web layer (mapping, status, JSON, validation) without a server.
- **`@SpringBootTest`** boots everything for true integration coverage.
- `./gradlew test` runs them all and produces an HTML report.

### Done when
- [ ] `TaskServiceTest` covers found/missing/create (with Mockito).
- [ ] `TaskControllerTest` (`@WebMvcTest`) covers list, 404, 400-validation, 201-create, and your PATCH case.
- [ ] An `@SpringBootTest` integration test round-trips through the real stack.
- [ ] `./gradlew test` is green.

Run `/review`, then `/next`. Reference: `solutions/lesson-08/`.

---

## Going deeper (optional)
- [Spring Boot — Testing](https://docs.spring.io/spring-boot/reference/testing/index.html)
- [Testing the web layer (guide)](https://spring.io/guides/gs/testing-web/)
- [Mockito](https://site.mockito.org/)

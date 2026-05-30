# Lesson 6 — Relationships & Queries

## Goal

Model real-world structure: group tasks into **task lists** with a JPA relationship, then query them powerfully using **derived query methods**, custom **`@Query`**, and built-in **pagination & sorting**.

---

## Concept

### Entity relationships

Real data is connected. A `TaskList` *has many* `Task`s; each `Task` *belongs to* one `TaskList`. JPA expresses this with annotations:

- `@ManyToOne` — many `Task`s → one `TaskList` (the foreign key lives on the `Task` side).
- `@OneToMany` — one `TaskList` → many `Task`s (the inverse side).

```java
// On Task (the owning side — holds the FK column task_list_id)
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "task_list_id")
private TaskList taskList;

// On TaskList (the inverse side)
@OneToMany(mappedBy = "taskList", cascade = CascadeType.ALL, orphanRemoval = true)
private List<Task> tasks = new ArrayList<>();
```

- **`fetch = LAZY`** — don't load the related entity until accessed (avoids loading the whole graph). Prefer LAZY for `@ManyToOne` in real apps.
- **`mappedBy`** — names the field that owns the relationship; prevents a duplicate join.
- **`cascade` / `orphanRemoval`** — propagate saves/deletes from parent to children.

> **Watch out for serialization loops:** if `Task` references `TaskList` and vice-versa, Jackson can recurse infinitely when producing JSON. We avoid this by returning **DTOs** (Lesson 4), not entities — DTOs expose only the fields you choose (e.g. `taskListId`, not the whole object).

### Derived query methods

Spring Data turns *method names* into queries. Declare them on the repository — no body:

```java
List<Task> findByDone(boolean done);
List<Task> findByTaskListId(Long taskListId);
List<Task> findByTitleContainingIgnoreCase(String fragment);
long countByDone(boolean done);
```

Spring parses `findBy` + property + keywords (`Containing`, `IgnoreCase`, `And`, `OrderBy`, …) and generates the query.

### Custom `@Query`

When method names get unwieldy, write JPQL (object-oriented SQL) directly:

```java
@Query("select t from Task t where t.done = false and t.taskList.id = :listId")
List<Task> findOpenTasksInList(@Param("listId") Long listId);
```

### Pagination & sorting

Long lists need paging. Spring Data does it for free: accept a `Pageable`, return a `Page`:

```java
Page<Task> findByDone(boolean done, Pageable pageable);
```

A controller can bind `?page=0&size=10&sort=title,asc` to a `Pageable` automatically.

---

## We code together

### 1. New entity: `TaskList`

`model/TaskList.java`:

```java
package com.example.taskmanager.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "task_lists")
public class TaskList {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @OneToMany(mappedBy = "taskList", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Task> tasks = new ArrayList<>();

    public TaskList() {}
    public TaskList(String name) { this.name = name; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public List<Task> getTasks() { return tasks; }
    public void setTasks(List<Task> tasks) { this.tasks = tasks; }
}
```

### 2. Add the relationship to `Task`

```java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "task_list_id")
private TaskList taskList;

public TaskList getTaskList() { return taskList; }
public void setTaskList(TaskList taskList) { this.taskList = taskList; }
```

### 3. Repositories with derived & custom queries

`repository/TaskListRepository.java`:

```java
public interface TaskListRepository extends JpaRepository<TaskList, Long> { }
```

Extend `repository/TaskRepository.java`:

```java
public interface TaskRepository extends JpaRepository<Task, Long> {
    Page<Task> findByDone(boolean done, Pageable pageable);
    List<Task> findByTaskListId(Long taskListId);
    List<Task> findByTitleContainingIgnoreCase(String fragment);
}
```

(Add the needed imports: `org.springframework.data.domain.Page`, `Pageable`.)

### 4. Expose paging in the controller

Update the list endpoint to support paging and an optional `done` filter. Return a `Page<TaskResponse>` (Spring serializes `Page` to JSON with content + paging metadata):

```java
@GetMapping
public Page<TaskResponse> list(
        @RequestParam(required = false) Boolean done,
        Pageable pageable) {
    Page<Task> page = (done == null)
        ? service.findAll(pageable)
        : service.findByDone(done, pageable);
    return page.map(TaskResponse::from);
}
```

Add matching `findAll(Pageable)` / `findByDone(boolean, Pageable)` methods to the service that delegate to the repository.

> Add a `taskListId` field to `TaskResponse` (and the create/update flow) so clients can see and set which list a task belongs to — without exposing the whole `TaskList` object.

---

## Run & verify

```bash
./gradlew bootRun

# create a list
curl -X POST localhost:8080/api/lists -H 'Content-Type: application/json' \
  -d '{"name":"Work"}'                       # (you'll add this endpoint — see Your turn)

# create tasks (optionally referencing a list via taskListId)
curl -X POST localhost:8080/api/tasks -H 'Content-Type: application/json' \
  -d '{"title":"Task A","taskListId":1}'

# paged + sorted listing
curl "localhost:8080/api/tasks?page=0&size=5&sort=title,asc"

# filter by completion, paged
curl "localhost:8080/api/tasks?done=false&page=0&size=10"
```

Check the SQL in the console — note the `task_list_id` foreign key column and the `join`/`where` clauses Spring Data generated.

---

## Your turn

1. Build a small **`TaskListController`** (`/api/lists`) with create + list + get-one, using a `TaskListService` and `TaskListRepository`. Use DTOs (`CreateListRequest`, `ListResponse` with `id`, `name`, and `taskCount`).
2. Add an endpoint `GET /api/lists/{id}/tasks` returning the tasks in that list (use `findByTaskListId`).
3. Add a search endpoint: `GET /api/tasks/search?q=foo` using `findByTitleContainingIgnoreCase`.
4. Verify pagination metadata appears in the JSON (`totalElements`, `totalPages`, `number`, `size`).

`/hint` if the relationship mapping or `Pageable` binding trips you up.

---

## Recap

- `@ManyToOne` / `@OneToMany` (+ `mappedBy`, `@JoinColumn`, `cascade`) model relationships; the FK lives on the `@ManyToOne` side.
- Return **DTOs** to avoid serialization loops and over-exposure.
- **Derived queries** (`findByX`) and **`@Query`** cover most data access without SQL.
- Accepting a **`Pageable`** and returning a **`Page`** gives paging + sorting almost for free.

### Done when
- [ ] `TaskList` entity + bidirectional relationship with `Task` exist.
- [ ] `TaskListRepository` and extended `TaskRepository` (derived + paged queries) exist.
- [ ] `/api/lists` CRUD-lite and `/api/lists/{id}/tasks` work.
- [ ] `/api/tasks` supports `?page=&size=&sort=` and `?done=`.
- [ ] `/api/tasks/search?q=` returns case-insensitive title matches.
- [ ] Responses use DTOs (no infinite JSON recursion).

Run `/review`, then `/next`. Reference: `solutions/lesson-06/`.

---

## Going deeper (optional)
- [Spring Data JPA — Query methods](https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html)
- [Pagination & sorting](https://docs.spring.io/spring-data/jpa/reference/repositories/core-extensions.html)
- [JPA associations](https://docs.spring.io/spring-framework/reference/data-access.html)

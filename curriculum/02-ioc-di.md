# Lesson 2 — Inversion of Control & Dependency Injection

## Goal

Understand the single most important idea in Spring: the **IoC container** and **dependency injection (DI)**. You'll create your first service and let Spring wire it into a controller — no `new` keyword in sight.

---

## Concept — who creates your objects?

In most code you write, *you* create the objects you need:

```java
public class TaskController {
    private TaskService service = new TaskService();   // you control creation
}
```

This couples `TaskController` tightly to `TaskService` — hard to swap, hard to test, and every class manages its own dependencies.

**Inversion of Control (IoC)** flips this: a **container** creates and manages your objects for you, and *gives* them to whoever needs them. You declare *what* you need; Spring decides *how* to build and supply it.

- **The container (a.k.a. the `ApplicationContext`)** is the registry of managed objects.
- **Beans** are the objects the container manages. You mark a class as a bean and Spring instantiates it once (by default a **singleton**) and reuses it.
- **Dependency Injection** is *how* the container hands beans their dependencies — most commonly through the **constructor**.

> **Why bother?** Loose coupling. Your controller asks for "a `TaskService`" and Spring provides one. You can swap implementations, share a single instance, and inject fakes in tests — without changing the consumer.

### Marking beans

Stereotype annotations tell Spring "manage this class as a bean":

- `@Component` — generic bean.
- `@Service` — a bean holding business logic (semantically a `@Component`).
- `@Repository` — a bean for data access.
- `@RestController` / `@Controller` — web beans.

`@SpringBootApplication` triggers **component scanning** of its package and sub-packages, so any class with these annotations is auto-registered.

### Constructor injection (the recommended way)

```java
@RestController
public class TaskController {
    private final TaskService service;

    public TaskController(TaskService service) {   // Spring passes the bean here
        this.service = service;
    }
}
```

Spring sees the constructor needs a `TaskService`, finds that bean in the container, and passes it in. Because there's a single constructor, no annotation is even required. `final` makes the dependency immutable — a good habit.

> Avoid field injection (`@Autowired` on a field). Constructor injection makes dependencies explicit, supports `final`, and is trivially testable.

---

## We code together

Let's give the app a real structure. We'll create a `service` package with a `TaskService`, and have a controller depend on it.

### 1. The service

`src/main/java/com/example/taskmanager/service/TaskService.java`:

```java
package com.example.taskmanager.service;

import org.springframework.stereotype.Service;

@Service
public class TaskService {

    public String greeting() {
        return "TaskService is managed by Spring!";
    }
}
```

`@Service` registers it as a bean. We'll fill it with real logic in Lesson 3.

### 2. A controller that depends on it

`src/main/java/com/example/taskmanager/controller/TaskController.java`:

```java
package com.example.taskmanager.controller;

import com.example.taskmanager.service.TaskService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TaskController {

    private final TaskService service;   // the dependency

    public TaskController(TaskService service) {   // injected by Spring
        this.service = service;
    }

    @GetMapping("/demo")
    public String demo() {
        return service.greeting();
    }
}
```

Notice: we never wrote `new TaskService()`. Spring creates one `TaskService` bean and injects it.

### 3. See the container at work (optional but illuminating)

You can peek at how many beans Spring registered. Temporarily edit your main class:

```java
@SpringBootApplication
public class TaskmanagerApplication {
    public static void main(String[] args) {
        var ctx = SpringApplication.run(TaskmanagerApplication.class, args);
        System.out.println("Beans loaded: " + ctx.getBeanDefinitionCount());
        System.out.println("Has TaskService? " + ctx.containsBean("taskService"));
    }
}
```

> Bean names default to the class name with a lowercase first letter (`taskService`). Revert this experiment afterward to keep `main` clean.

---

## Run & verify

```bash
./gradlew bootRun
curl http://localhost:8080/demo
# → TaskService is managed by Spring!
```

If you added the bean-count experiment, the console prints how many beans Spring created (it'll be a few hundred — most are Spring's own auto-configured beans).

---

## Your turn

1. Add a second method to `TaskService`, e.g. `int taskCount()` that returns a hardcoded number for now.
2. Add a `@GetMapping("/count")` method in `TaskController` that returns it.
3. Create a *separate* `@Service` class (e.g. `ClockService` with a method returning the current time as a `String`), inject **both** services into `TaskController`'s constructor, and expose the time at `/time`.

The goal: feel how easy it is to add a bean and have Spring wire it. `/hint` if needed.

---

## Recap

- **IoC**: the container creates and owns your objects; you declare needs, Spring supplies them.
- **Beans** are container-managed objects; `@Service`/`@Component`/`@Repository`/`@RestController` register them via component scanning.
- **Constructor injection** is the preferred DI style — explicit, `final`, testable.

### Done when
- [ ] `TaskService` exists and is annotated `@Service`.
- [ ] `TaskController` receives `TaskService` via its constructor (no `new`).
- [ ] `/demo`, `/count`, and `/time` all respond.
- [ ] You injected two services into one controller.

Run `/review`, then `/next`.

---

## Going deeper (optional)
- [Spring — IoC container](https://docs.spring.io/spring-framework/reference/core/beans.html)
- [Spring Boot — Using @SpringBootApplication](https://docs.spring.io/spring-boot/reference/using/using-the-springbootapplication-annotation.html)

# Lesson 9 — Configuration & Cross-Cutting Concerns

## Goal

Make the app configurable and observable. You'll bind your own settings with **`@ConfigurationProperties`**, add structured **logging**, and meet **AOP** (Aspect-Oriented Programming) by writing a tiny aspect that logs how long each service call takes — without touching the service code.

---

## Concept

### Type-safe configuration with `@ConfigurationProperties`

Hardcoding values (page sizes, feature limits, messages) is brittle. Spring lets you define your own properties and bind them to a typed object:

```properties
taskmanager.default-page-size=20
taskmanager.max-title-length=200
taskmanager.banner=Welcome to Task Manager
```

```java
@ConfigurationProperties(prefix = "taskmanager")
public record AppProperties(int defaultPageSize, int maxTitleLength, String banner) {}
```

Inject `AppProperties` like any bean. Values come from properties files, env vars, or profiles — and you get type safety and IDE completion.

### Logging

Spring Boot uses **SLF4J + Logback** out of the box. Get a logger per class and log at appropriate levels:

```java
private static final Logger log = LoggerFactory.getLogger(TaskService.class);
log.info("Created task id={}", task.getId());
log.debug("Full task: {}", task);
```

Control verbosity per package in properties:

```properties
logging.level.com.example.taskmanager=DEBUG
logging.level.org.hibernate.SQL=DEBUG
```

> Use placeholders (`{}`), not string concatenation — the message is only built if that level is enabled.

### Cross-cutting concerns & AOP

Some behavior (logging, timing, security checks, transactions) cuts *across* many methods. Scattering it everywhere is noise. **AOP** lets you define an **aspect** — code that runs *around* matched methods — declared in one place. You actually already use AOP: `@Transactional` is implemented with it.

We'll write an aspect that times every method in the `service` package. The service classes stay clean; the cross-cutting concern lives in one aspect.

---

## We code together

### 1. Define and enable configuration properties

`config/AppProperties.java`:

```java
package com.example.taskmanager.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "taskmanager")
public record AppProperties(
        int defaultPageSize,
        int maxTitleLength,
        String banner
) {}
```

Enable scanning of it on the main class:

```java
@SpringBootApplication
@ConfigurationPropertiesScan          // discovers @ConfigurationProperties beans
public class TaskmanagerApplication { ... }
```

Add to `application.properties`:

```properties
taskmanager.default-page-size=20
taskmanager.max-title-length=200
taskmanager.banner=Welcome to Task Manager
```

Use it somewhere visible — e.g. inject `AppProperties` into `HelloController` and return the banner:

```java
@RestController
public class HelloController {
    private final AppProperties props;
    public HelloController(AppProperties props) { this.props = props; }

    @GetMapping("/")
    public String home() { return props.banner(); }
}
```

### 2. Add logging to the service

In `TaskService`:

```java
private static final Logger log = LoggerFactory.getLogger(TaskService.class);

public Task create(Task task) {
    task.setId(null);
    Task saved = repository.save(task);
    log.info("Created task id={} title='{}'", saved.getId(), saved.getTitle());
    return saved;
}
```

Set levels in `application.properties`:

```properties
logging.level.com.example.taskmanager=DEBUG
```

### 3. Add the AspectJ dependency and a timing aspect

`build.gradle`:

```groovy
implementation 'org.springframework.boot:spring-boot-starter-aop'
```

`aspect/TimingAspect.java`:

```java
package com.example.taskmanager.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class TimingAspect {

    private static final Logger log = LoggerFactory.getLogger(TimingAspect.class);

    // run "around" every method in the service package
    @Around("execution(* com.example.taskmanager.service..*(..))")
    public Object timeMethod(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            long micros = (System.nanoTime() - start) / 1_000;
            log.debug("{} took {} µs", joinPoint.getSignature().toShortString(), micros);
        }
    }
}
```

No service code changed — yet every service call is now timed. That's the power of AOP.

---

## Run & verify

```bash
./gradlew bootRun

curl localhost:8080/                 # returns the configurable banner
curl -X POST localhost:8080/api/tasks -H 'Content-Type: application/json' \
  -d '{"title":"Configured task"}'
```

Watch the console: you'll see your `INFO Created task id=...` log line **and** the aspect's `DEBUG ... took N µs` timing for each service method. Try overriding the banner without recompiling:

```bash
TASKMANAGER_BANNER="Hello from an env var" ./gradlew bootRun
curl localhost:8080/
```

---

## Your turn

1. Use `AppProperties.defaultPageSize()` as the fallback page size in your list endpoint when no `size` is supplied.
2. Add a new property `taskmanager.feature.search-enabled=true`, bind it, and have the search endpoint return `404`/`403` (your choice) when it's disabled.
3. Add an `@Around` (or `@AfterThrowing`) advice that logs when a service method throws, including the exception type.
4. Bump `logging.level.com.example.taskmanager` to `INFO` and confirm the timing `DEBUG` lines disappear.

`/hint` for help with the pointcut expression or property binding.

---

## Recap

- **`@ConfigurationProperties`** binds external settings to a typed bean — no magic strings, full type safety.
- **SLF4J logging** with per-package levels gives controllable, structured output; use `{}` placeholders.
- **AOP aspects** centralize cross-cutting concerns (timing, logging) without polluting business code; `@Transactional` is AOP under the hood.

### Done when
- [ ] `AppProperties` is bound (`@ConfigurationPropertiesScan`) and used (banner + default page size).
- [ ] The service logs meaningful events at sensible levels.
- [ ] A `@Aspect` times (and/or logs errors for) service methods without modifying them.
- [ ] You can change behavior via an env var and adjust log verbosity via properties.

Run `/review`, then `/next`. Reference: `solutions/lesson-09/`.

---

## Going deeper (optional)
- [`@ConfigurationProperties`](https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.typesafe-configuration-properties)
- [Spring AOP](https://docs.spring.io/spring-framework/reference/core/aop.html)
- [Logging](https://docs.spring.io/spring-boot/reference/features/logging.html)

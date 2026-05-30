# Lesson 1 — Java Primer (the fast track)

## Goal

Get just enough Java fluency to read and write Spring code confidently. You already program — this lesson maps your existing knowledge onto Java's syntax and idioms, and highlights the few things Spring leans on heavily (types, records, generics, `Optional`, streams, annotations).

> We keep this brisk. Skim what you know; slow down on records, `Optional`, and annotations — Spring uses them constantly.

---

## Concept — Java in one page

### Everything lives in a class, and types are explicit

```java
package com.example.taskmanager;   // matches the folder path

public class Demo {                // file name must match: Demo.java
    public static void main(String[] args) {
        String name = "Ada";       // type comes before the variable name
        int count = 3;             // primitives: int, long, double, boolean...
        var label = "auto-typed";  // `var` infers the type (still static!)
        System.out.println(name + " " + count + " " + label);
    }
}
```

- **Statically typed:** every variable has a type known at compile time. The compiler catches type errors before you run — different from Python/JS.
- **Primitives vs objects:** `int`, `double`, `boolean` are lightweight primitives; their object versions (`Integer`, `Double`, `Boolean`) can be `null` and go in collections.

### Classes, fields, constructors

```java
public class Task {
    private Long id;              // fields are private by default convention
    private String title;
    private boolean done;

    public Task(Long id, String title) {   // constructor
        this.id = id;
        this.title = title;
        this.done = false;
    }

    public String getTitle() { return title; }     // getter
    public void setTitle(String t) { this.title = t; }   // setter
    public boolean isDone() { return done; }
}
```

Java convention is **private fields + public getters/setters**. Verbose, yes — which is exactly why **records** exist.

### Records — concise immutable data carriers

For plain data (like API request/response objects), a `record` removes the boilerplate:

```java
public record CreateTaskRequest(String title, String description) {}
```

That one line gives you a constructor, `title()`/`description()` accessors, `equals`, `hashCode`, and `toString`. Records are immutable. We'll use them for DTOs in Lesson 4.

### Collections & generics

Generics (`<...>`) say *what's inside* a collection — like typed lists:

```java
import java.util.*;

List<String> names = new ArrayList<>();   // a list of Strings
names.add("Ada");
Map<Long, Task> byId = new HashMap<>();   // keys=Long, values=Task
byId.put(1L, new Task(1L, "Write code"));

for (String n : names) { … }              // enhanced for-loop
```

The `<String>` is enforced at compile time — you can't accidentally put an `int` in. Spring Data returns `List<Task>`, `Optional<Task>`, etc., so generics are everywhere.

### `Optional` — no more accidental nulls

`Optional<T>` represents "a value that might be absent" explicitly, instead of returning `null` and hoping the caller checks:

```java
Optional<Task> maybe = repository.findById(1L);
if (maybe.isPresent()) { Task t = maybe.get(); }
// or, idiomatically:
Task t = maybe.orElseThrow(() -> new TaskNotFoundException(1L));
```

Spring Data's `findById` returns `Optional<Task>` — you'll use this pattern a lot.

### Lambdas & streams — functional data processing

Like `map`/`filter` in other languages:

```java
List<Task> tasks = …;
List<String> openTitles = tasks.stream()
    .filter(task -> !task.isDone())     // lambda: param -> expression
    .map(Task::getTitle)                // method reference
    .toList();
```

### Exceptions

```java
public Task find(Long id) {
    if (id == null) throw new IllegalArgumentException("id required");
    …
}
```

Spring turns exceptions into HTTP responses (Lesson 4). Unlike older Java, you rarely need `try/catch` everywhere — let exceptions bubble and handle them centrally.

### Annotations — metadata that Spring reads

`@SpringBootApplication`, `@RestController`, `@GetMapping`… An annotation is a label on a class/method/field that frameworks inspect at runtime to wire behavior. They start with `@`. You won't write your own much, but you'll *apply* them constantly — they're how you talk to Spring.

---

## We code together

Let's run a few of these without Spring, to feel the syntax. Create a scratch file `taskmanager/src/main/java/com/example/taskmanager/Primer.java`:

```java
package com.example.taskmanager;

import java.util.*;

public class Primer {
    record Task(Long id, String title, boolean done) {}

    public static void main(String[] args) {
        List<Task> tasks = new ArrayList<>();
        tasks.add(new Task(1L, "Learn records", true));
        tasks.add(new Task(2L, "Learn streams", false));
        tasks.add(new Task(3L, "Build an API", false));

        List<String> open = tasks.stream()
            .filter(t -> !t.done())
            .map(Task::title)
            .toList();

        System.out.println("Open tasks: " + open);

        Optional<Task> first = tasks.stream().findFirst();
        System.out.println("First: " + first.map(Task::title).orElse("none"));
    }
}
```

Run just this class:

```bash
cd taskmanager
./gradlew compileJava            # compiles everything
# run the single class with the JDK's source launcher:
java src/main/java/com/example/taskmanager/Primer.java
```

> `java SomeFile.java` (single-file source mode) is a handy JDK feature for quick experiments — no manual compile step. You should see the open tasks and the first title printed.

---

## Your turn

Extend `Primer.java`:

1. Add a method `long countDone(List<Task> tasks)` that uses a stream to count completed tasks (`.filter(...).count()`).
2. Print the count from `main`.
3. Add a `Map<Long, Task>` built from the list (key = `id`), and look up task `2L`, printing its title via `Optional`/`getOrDefault`.

Try it with `/hint` if you get stuck on stream or map syntax.

---

## Run & verify

```bash
java src/main/java/com/example/taskmanager/Primer.java
# Open tasks: [Learn streams, Build an API]
# First: Learn records
# Done count: 1
# Task 2: Learn streams
```

When you're done experimenting, you can delete `Primer.java` — we won't need it. (It won't interfere, but the next lessons build the real app.)

---

## Recap

- Java is **statically typed**; types come before names; everything is in a class.
- **Records** = concise immutable data (great for DTOs). **Generics** type your collections.
- **`Optional`** makes absence explicit; **streams + lambdas** process collections functionally.
- **Annotations** are metadata Spring reads to wire your app.

### Done when
- [ ] `Primer.java` compiles and runs.
- [ ] You added `countDone` using a stream and printed it.
- [ ] You built a `Map` and looked up a task via its id.
- [ ] You can read a record, a generic type, and an `Optional` without flinching.

Run `/review`, then `/next`.

---

## Going deeper (optional)
- [Java Records](https://docs.oracle.com/en/java/javase/21/language/records.html)
- [The Java Tutorials — Collections](https://docs.oracle.com/javase/tutorial/collections/)
- [`Optional` API](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Optional.html)

package com.example.taskmanager.service;

import com.example.taskmanager.model.Task;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Lesson 3: business logic backed by an in-memory store.
 * The store is replaced by a JPA repository in Lesson 5 — the controller barely changes.
 */
@Service
public class TaskService {

    private final Map<Long, Task> store = new ConcurrentHashMap<>();
    private final AtomicLong idSeq = new AtomicLong(0);

    public List<Task> findAll() {
        return new ArrayList<>(store.values());
    }

    public List<Task> findByDone(boolean done) {
        return store.values().stream()
                .filter(task -> task.isDone() == done)
                .toList();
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
        if (!store.containsKey(id)) {
            return Optional.empty();
        }
        updated.setId(id);
        store.put(id, updated);
        return Optional.of(updated);
    }

    public boolean delete(Long id) {
        return store.remove(id) != null;
    }
}

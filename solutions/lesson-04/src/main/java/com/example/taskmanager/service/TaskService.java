package com.example.taskmanager.service;

import com.example.taskmanager.exception.TaskNotFoundException;
import com.example.taskmanager.model.Task;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Lesson 4: still an in-memory store, but now the service throws
 * TaskNotFoundException instead of returning Optional to the controller.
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

    public Task getOrThrow(Long id) {
        Task task = store.get(id);
        if (task == null) {
            throw new TaskNotFoundException(id);
        }
        return task;
    }

    public Task create(Task task) {
        long id = idSeq.incrementAndGet();
        task.setId(id);
        store.put(id, task);
        return task;
    }

    public Task update(Long id, Task updated) {
        getOrThrow(id);
        updated.setId(id);
        store.put(id, updated);
        return updated;
    }

    public Task markDone(Long id) {
        Task task = getOrThrow(id);
        task.setDone(true);
        return task;
    }

    public void delete(Long id) {
        getOrThrow(id);
        store.remove(id);
    }
}

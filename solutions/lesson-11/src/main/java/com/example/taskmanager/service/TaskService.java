package com.example.taskmanager.service;

import com.example.taskmanager.exception.TaskListNotFoundException;
import com.example.taskmanager.exception.TaskNotFoundException;
import com.example.taskmanager.model.Task;
import com.example.taskmanager.model.TaskList;
import com.example.taskmanager.repository.TaskListRepository;
import com.example.taskmanager.repository.TaskRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskService {

    private static final Logger log = LoggerFactory.getLogger(TaskService.class);

    private final TaskRepository taskRepository;
    private final TaskListRepository taskListRepository;

    public TaskService(TaskRepository taskRepository, TaskListRepository taskListRepository) {
        this.taskRepository = taskRepository;
        this.taskListRepository = taskListRepository;
    }

    public Page<Task> findAll(Pageable pageable) {
        return taskRepository.findAll(pageable);
    }

    public Page<Task> findByDone(boolean done, Pageable pageable) {
        return taskRepository.findByDone(done, pageable);
    }

    public List<Task> search(String fragment) {
        return taskRepository.findByTitleContainingIgnoreCase(fragment);
    }

    public List<Task> findByListId(Long listId) {
        requireList(listId);
        return taskRepository.findByTaskListId(listId);
    }

    public Task getOrThrow(Long id) {
        return taskRepository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }

    public Task create(Task task, Long taskListId) {
        task.setId(null);
        task.setTaskList(resolveList(taskListId));
        Task saved = taskRepository.save(task);
        log.info("Created task id={} title='{}'", saved.getId(), saved.getTitle());
        return saved;
    }

    public Task update(Long id, Task updated, Long taskListId) {
        Task existing = getOrThrow(id);
        existing.setTitle(updated.getTitle());
        existing.setDescription(updated.getDescription());
        existing.setDone(updated.isDone());
        existing.setTaskList(resolveList(taskListId));
        return taskRepository.save(existing);
    }

    public Task markDone(Long id) {
        Task task = getOrThrow(id);
        task.setDone(true);
        return taskRepository.save(task);
    }

    public void delete(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new TaskNotFoundException(id);
        }
        taskRepository.deleteById(id);
    }

    private TaskList resolveList(Long taskListId) {
        if (taskListId == null) {
            return null;
        }
        return taskListRepository.findById(taskListId)
                .orElseThrow(() -> new TaskListNotFoundException(taskListId));
    }

    private void requireList(Long listId) {
        if (!taskListRepository.existsById(listId)) {
            throw new TaskListNotFoundException(listId);
        }
    }
}

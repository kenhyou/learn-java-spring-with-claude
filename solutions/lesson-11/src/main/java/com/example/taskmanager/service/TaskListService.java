package com.example.taskmanager.service;

import com.example.taskmanager.exception.TaskListNotFoundException;
import com.example.taskmanager.model.TaskList;
import com.example.taskmanager.repository.TaskListRepository;
import com.example.taskmanager.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskListService {

    private final TaskListRepository repository;
    private final TaskRepository taskRepository;

    public TaskListService(TaskListRepository repository, TaskRepository taskRepository) {
        this.repository = repository;
        this.taskRepository = taskRepository;
    }

    public List<TaskList> findAll() {
        return repository.findAll();
    }

    public TaskList getOrThrow(Long id) {
        return repository.findById(id).orElseThrow(() -> new TaskListNotFoundException(id));
    }

    public TaskList create(String name) {
        return repository.save(new TaskList(name));
    }

    public long taskCount(Long listId) {
        return taskRepository.countByTaskListId(listId);
    }
}

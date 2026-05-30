package com.example.taskmanager.exception;

public class TaskListNotFoundException extends RuntimeException {

    public TaskListNotFoundException(Long id) {
        super("Task list not found: " + id);
    }
}

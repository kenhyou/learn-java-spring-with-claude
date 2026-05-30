package com.example.taskmanager.dto;

import com.example.taskmanager.model.Task;

/**
 * What the API returns. We choose exactly which fields to expose, decoupling the
 * API contract from the internal model.
 */
public record TaskResponse(Long id, String title, String description, boolean done) {

    public static TaskResponse from(Task task) {
        return new TaskResponse(task.getId(), task.getTitle(), task.getDescription(), task.isDone());
    }
}

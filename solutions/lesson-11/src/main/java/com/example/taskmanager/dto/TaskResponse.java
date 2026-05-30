package com.example.taskmanager.dto;

import com.example.taskmanager.model.Task;

/**
 * Exposes the task-list relationship as a plain id (taskListId), never the whole
 * TaskList object — which avoids infinite JSON recursion and over-exposure.
 */
public record TaskResponse(Long id, String title, String description, boolean done, Long taskListId) {

    public static TaskResponse from(Task task) {
        // Reading the id off a lazy @ManyToOne proxy does not trigger a DB load.
        Long listId = (task.getTaskList() != null) ? task.getTaskList().getId() : null;
        return new TaskResponse(task.getId(), task.getTitle(), task.getDescription(), task.isDone(), listId);
    }
}

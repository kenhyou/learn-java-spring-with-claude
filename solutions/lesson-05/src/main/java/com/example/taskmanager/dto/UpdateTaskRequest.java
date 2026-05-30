package com.example.taskmanager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * What a client may send to fully update a task. Unlike create, done is settable here.
 */
public record UpdateTaskRequest(

        @NotBlank(message = "title is required")
        @Size(min = 3, max = 200, message = "title must be between 3 and 200 characters")
        String title,

        @Size(max = 1000, message = "description must be at most 1000 characters")
        String description,

        boolean done
) {
}

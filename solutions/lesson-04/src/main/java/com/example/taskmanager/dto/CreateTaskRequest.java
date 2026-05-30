package com.example.taskmanager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * What a client may send to create a task. Note: no id and no done — those are
 * controlled by the server. Validation runs before the controller method.
 */
public record CreateTaskRequest(

        @NotBlank(message = "title is required")
        @Size(min = 3, max = 200, message = "title must be between 3 and 200 characters")
        String title,

        @Size(max = 1000, message = "description must be at most 1000 characters")
        String description
) {
}

package com.example.taskmanager.dto;

import com.example.taskmanager.model.TaskList;

public record ListResponse(Long id, String name, long taskCount) {

    public static ListResponse of(TaskList list, long taskCount) {
        return new ListResponse(list.getId(), list.getName(), taskCount);
    }
}

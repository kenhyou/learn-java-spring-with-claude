package com.example.taskmanager.controller;

import com.example.taskmanager.dto.CreateListRequest;
import com.example.taskmanager.dto.ListResponse;
import com.example.taskmanager.dto.TaskResponse;
import com.example.taskmanager.model.TaskList;
import com.example.taskmanager.service.TaskListService;
import com.example.taskmanager.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/lists")
public class TaskListController {

    private final TaskListService listService;
    private final TaskService taskService;

    public TaskListController(TaskListService listService, TaskService taskService) {
        this.listService = listService;
        this.taskService = taskService;
    }

    @GetMapping
    public List<ListResponse> list() {
        return listService.findAll().stream()
                .map(l -> ListResponse.of(l, listService.taskCount(l.getId())))
                .toList();
    }

    @GetMapping("/{id}")
    public ListResponse getOne(@PathVariable Long id) {
        TaskList list = listService.getOrThrow(id);
        return ListResponse.of(list, listService.taskCount(id));
    }

    @PostMapping
    public ResponseEntity<ListResponse> create(@Valid @RequestBody CreateListRequest request) {
        TaskList created = listService.create(request.name());
        URI location = URI.create("/api/lists/" + created.getId());
        return ResponseEntity.created(location).body(ListResponse.of(created, 0));
    }

    @GetMapping("/{id}/tasks")
    public List<TaskResponse> tasksInList(@PathVariable Long id) {
        return taskService.findByListId(id).stream().map(TaskResponse::from).toList();
    }
}

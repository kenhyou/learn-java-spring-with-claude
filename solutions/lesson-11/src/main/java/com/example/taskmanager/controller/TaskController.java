package com.example.taskmanager.controller;

import com.example.taskmanager.dto.CreateTaskRequest;
import com.example.taskmanager.dto.TaskResponse;
import com.example.taskmanager.dto.UpdateTaskRequest;
import com.example.taskmanager.model.Task;
import com.example.taskmanager.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@Tag(name = "Tasks", description = "Create, read, update and delete tasks")
public class TaskController {

    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    @Operation(summary = "List tasks", description = "Paged listing, optionally filtered by completion.")
    @GetMapping
    public Page<TaskResponse> list(@RequestParam(required = false) Boolean done, Pageable pageable) {
        Page<Task> page = (done == null)
                ? service.findAll(pageable)
                : service.findByDone(done, pageable);
        return page.map(TaskResponse::from);
    }

    @GetMapping("/search")
    public List<TaskResponse> search(@RequestParam String q) {
        return service.search(q).stream().map(TaskResponse::from).toList();
    }

    @GetMapping("/{id}")
    public TaskResponse getOne(@PathVariable Long id) {
        return TaskResponse.from(service.getOrThrow(id));
    }

    @Operation(summary = "Create a task")
    @PostMapping
    public ResponseEntity<TaskResponse> create(@Valid @RequestBody CreateTaskRequest request) {
        Task created = service.create(
                new Task(null, request.title(), request.description(), false),
                request.taskListId());
        URI location = URI.create("/api/tasks/" + created.getId());
        return ResponseEntity.created(location).body(TaskResponse.from(created));
    }

    @PutMapping("/{id}")
    public TaskResponse update(@PathVariable Long id, @Valid @RequestBody UpdateTaskRequest request) {
        Task updated = service.update(id,
                new Task(id, request.title(), request.description(), request.done()),
                request.taskListId());
        return TaskResponse.from(updated);
    }

    @PatchMapping("/{id}/done")
    public TaskResponse markDone(@PathVariable Long id) {
        return TaskResponse.from(service.markDone(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}

package com.example.taskmanager.service;

import com.example.taskmanager.exception.TaskNotFoundException;
import com.example.taskmanager.model.Task;
import com.example.taskmanager.repository.TaskListRepository;
import com.example.taskmanager.repository.TaskRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TaskServiceTest {

    private final TaskRepository taskRepository = mock(TaskRepository.class);
    private final TaskListRepository taskListRepository = mock(TaskListRepository.class);
    private final TaskService service = new TaskService(taskRepository, taskListRepository);

    @Test
    void getOrThrow_returnsTask_whenPresent() {
        Task task = new Task(1L, "Test", null, false);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        assertThat(service.getOrThrow(1L).getTitle()).isEqualTo("Test");
    }

    @Test
    void getOrThrow_throws_whenMissing() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getOrThrow(99L))
                .isInstanceOf(TaskNotFoundException.class);
    }

    @Test
    void create_assignsNullIdAndSaves() {
        Task input = new Task(123L, "New", null, false);
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        service.create(input, null);

        verify(taskRepository).save(argThat(t -> t.getId() == null));
    }

    @Test
    void update_copiesFieldsOntoExistingTask() {
        Task existing = new Task(1L, "Old title", "old", false);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        Task result = service.update(1L, new Task(1L, "New title", "new", true), null);

        assertThat(result.getTitle()).isEqualTo("New title");
        assertThat(result.isDone()).isTrue();
    }
}

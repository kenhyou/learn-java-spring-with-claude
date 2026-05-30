package com.example.taskmanager.repository;

import com.example.taskmanager.model.Task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    Page<Task> findByDone(boolean done, Pageable pageable);

    List<Task> findByTaskListId(Long taskListId);

    List<Task> findByTitleContainingIgnoreCase(String fragment);

    long countByTaskListId(Long taskListId);
}

package com.example.taskmanager.repository;

import com.example.taskmanager.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Spring Data generates the implementation at runtime: save, findById, findAll,
 * deleteById, count, existsById... plus the derived query below.
 */
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByDone(boolean done);
}

package org.example.tasktracker.repository;

import java.util.List;

import org.example.tasktracker.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Integer> {
    List<Task> findByProjectIdOrderByIdAsc(Integer projectId);
}

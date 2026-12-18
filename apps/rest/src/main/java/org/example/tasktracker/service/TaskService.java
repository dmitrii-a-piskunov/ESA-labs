package org.example.tasktracker.service;

import java.util.List;
import java.util.Optional;

import org.example.tasktracker.model.Project;
import org.example.tasktracker.model.Task;
import org.example.tasktracker.repository.ProjectRepository;
import org.example.tasktracker.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;

    public TaskService(TaskRepository taskRepository, ProjectRepository projectRepository) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
    }

    @Transactional(readOnly = true)
    public List<Task> findByProjectId(Integer projectId) {
        return taskRepository.findByProjectIdOrderByIdAsc(projectId);
    }

    @Transactional(readOnly = true)
    public Optional<Task> findById(Integer id) {
        return taskRepository.findById(id);
    }

    @Transactional
    public Optional<Task> createTask(Integer projectId, String name, String description) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название задачи обязательно");
        }
        Project project = projectRepository.findById(projectId).orElse(null);
        if (project == null) {
            return Optional.empty();
        }
        Task task = new Task(name.strip(), description, project);
        return Optional.of(taskRepository.save(task));
    }

    @Transactional
    public boolean create(Integer projectId, String name, String description) {
        return createTask(projectId, name, description).isPresent();
    }

    @Transactional
    public Optional<Task> updateTask(Integer id, String name, String description, boolean completed) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название задачи обязательно");
        }
        Task task = taskRepository.findById(id).orElse(null);
        if (task == null) {
            return Optional.empty();
        }
        task.setName(name.strip());
        task.setDescription(description);
        task.setCompleted(completed);
        return Optional.of(task);
    }

    @Transactional
    public Integer update(Integer id, String name, String description, boolean completed) {
        return updateTask(id, name, description, completed)
                .map(task -> task.getProject().getId())
                .orElse(null);
    }

    @Transactional
    public Integer updateCompleted(Integer id, boolean completed) {
        Task task = taskRepository.findById(id).orElse(null);
        if (task == null) {
            return null;
        }

        task.setCompleted(completed);

        Integer projectId = task.getProject().getId();
        return projectId;
    }

    @Transactional
    public Integer delete(Integer id) {
        Task task = taskRepository.findById(id).orElse(null);
        if (task == null) {
            return null;
        }
        Integer projectId = task.getProject().getId();
        taskRepository.delete(task);
        return projectId;
    }
}

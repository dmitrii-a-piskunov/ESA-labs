package org.example.tasktracker.service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.example.tasktracker.jms.EntityChangeEvent;
import org.example.tasktracker.model.Project;
import org.example.tasktracker.model.Task;
import org.example.tasktracker.repository.ProjectRepository;
import org.example.tasktracker.repository.TaskRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final ApplicationEventPublisher eventPublisher;

    public TaskService(
            TaskRepository taskRepository,
            ProjectRepository projectRepository,
            ApplicationEventPublisher eventPublisher) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.eventPublisher = eventPublisher;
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
        Task saved = taskRepository.save(task);
        eventPublisher.publishEvent(new EntityChangeEvent(
                "CREATE",
                "Task",
                saved.getId(),
                saved.getName(),
                "Создана задача: name=" + saved.getName() + ", projectId=" + project.getId() + ", description=" + saved.getDescription(),
                Instant.now()));
        return Optional.of(saved);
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
        eventPublisher.publishEvent(new EntityChangeEvent(
                "UPDATE",
                "Task",
                task.getId(),
                task.getName(),
                "Обновлена задача: name=" + task.getName()
                        + ", projectId=" + task.getProject().getId()
                        + ", completed=" + task.isCompleted()
                        + ", description=" + task.getDescription(),
                Instant.now()));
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
        eventPublisher.publishEvent(new EntityChangeEvent(
                "UPDATE",
                "Task",
                task.getId(),
                task.getName(),
                "Изменён статус задачи: name=" + task.getName() + ", completed=" + completed,
                Instant.now()));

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
        eventPublisher.publishEvent(new EntityChangeEvent(
                "DELETE",
                "Task",
                task.getId(),
                task.getName(),
                "Удалена задача: name=" + task.getName() + ", projectId=" + projectId,
                Instant.now()));
        return projectId;
    }
}

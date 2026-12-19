package org.example.tasktracker.service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.example.tasktracker.jms.EntityChangeEvent;
import org.example.tasktracker.model.Project;
import org.example.tasktracker.repository.ProjectRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final ApplicationEventPublisher eventPublisher;

    public ProjectService(ProjectRepository projectRepository, ApplicationEventPublisher eventPublisher) {
        this.projectRepository = projectRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional(readOnly = true)
    public List<Project> findAll() {
        return projectRepository.findAll(Sort.by("id"));
    }

    @Transactional
    public Project create(String name, String description) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название проекта обязательно");
        }
        Project project = new Project(name.strip(), description);
        Project saved = projectRepository.save(project);
        eventPublisher.publishEvent(new EntityChangeEvent(
                "CREATE",
                "Project",
                saved.getId(),
                saved.getName(),
                "Создан проект: name=" + saved.getName() + ", description=" + saved.getDescription(),
                Instant.now()));
        return saved;
    }

    @Transactional(readOnly = true)
    public Optional<Project> findById(Integer id) {
        return projectRepository.findById(id);
    }

    @Transactional
    public Optional<Project> updateProject(Integer id, String name, String description) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название проекта обязательно");
        }
        Project project = projectRepository.findById(id).orElse(null);
        if (project == null) {
            return Optional.empty();
        }
        project.setName(name.strip());
        project.setDescription(description);
        eventPublisher.publishEvent(new EntityChangeEvent(
                "UPDATE",
                "Project",
                project.getId(),
                project.getName(),
                "Обновлён проект: name=" + project.getName() + ", description=" + project.getDescription(),
                Instant.now()));
        return Optional.of(project);
    }

    @Transactional
    public boolean update(Integer id, String name, String description) {
        return updateProject(id, name, description).isPresent();
    }

    public enum DeleteResult {
        NOT_FOUND,
        PROTECTED,
        DELETED
    }

    @Transactional
    public DeleteResult delete(Integer id) {
        Project project = projectRepository.findById(id).orElse(null);
        if (project == null) {
            return DeleteResult.NOT_FOUND;
        }

        if (project.isInbox()) {
            return DeleteResult.PROTECTED;
        }

        projectRepository.delete(project);
        eventPublisher.publishEvent(new EntityChangeEvent(
                "DELETE",
                "Project",
                project.getId(),
                project.getName(),
                "Удалён проект: name=" + project.getName(),
                Instant.now()));
        return DeleteResult.DELETED;
    }
}

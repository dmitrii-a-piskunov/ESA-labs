package org.example.tasktracker.service;

import java.util.List;
import java.util.Optional;

import org.example.tasktracker.model.Project;
import org.example.tasktracker.repository.ProjectRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProjectService {
    private final ProjectRepository projectRepository;

    public ProjectService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    @Transactional(readOnly = true)
    public List<Project> findAll() {
        return projectRepository.findAll(Sort.by("id"));
    }

    @Transactional
    public void create(String name, String description) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название проекта обязательно");
        }
        Project project = new Project(name.strip(), description);
        projectRepository.save(project);
    }

    @Transactional(readOnly = true)
    public Optional<Project> findById(Integer id) {
        return projectRepository.findById(id);
    }

    @Transactional
    public boolean update(Integer id, String name, String description) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название проекта обязательно"); 
        }
        Project project = projectRepository.findById(id).orElse(null);
        if (project == null) {
            return false;
        }
        project.setName(name.strip());
        project.setDescription(description);
        return true;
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
        return DeleteResult.DELETED;
    }
}

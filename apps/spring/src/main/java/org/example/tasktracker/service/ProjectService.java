package org.example.tasktracker.service;

import java.util.List;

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
}

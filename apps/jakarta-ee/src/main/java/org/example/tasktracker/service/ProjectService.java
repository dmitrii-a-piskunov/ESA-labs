package org.example.tasktracker.service;

import java.util.List;

import org.example.tasktracker.model.Project;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Stateless
public class ProjectService {
    @PersistenceContext(unitName = "taskTrackerPU")
    private EntityManager entityManager;

    public List<Project> findAll() {
        return entityManager
                .createQuery("SELECT p FROM Project p ORDER BY p.id", Project.class)
                .getResultList();
    }

    public void create(String name, String description) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название проекта обязательно");
        }
        Project project = new Project(name.strip(), description);
        entityManager.persist(project);
    }

    public Project findById(Integer id) {
        return entityManager.find(Project.class, id);
    }

    public boolean update(Integer id, String name, String description) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название проекта обязательно");
        }
        Project project = entityManager.find(Project.class, id);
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

    public DeleteResult delete(Integer id) {
        Project project = entityManager.find(Project.class, id);
        if (project == null) {
            return DeleteResult.NOT_FOUND;
        }

        if (project.isInbox()) {
            return DeleteResult.PROTECTED;
        }

        entityManager.remove(project);
        return DeleteResult.DELETED;
    }
}

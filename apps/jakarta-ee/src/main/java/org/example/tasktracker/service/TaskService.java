package org.example.tasktracker.service;

import java.util.List;

import org.example.tasktracker.model.Project;
import org.example.tasktracker.model.Task;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Stateless
public class TaskService {
    @PersistenceContext(unitName = "taskTrackerPU")
    private EntityManager entityManager;

    public List<Task> findByProjectId(Integer projectId) {
        return entityManager
        .createQuery("SELECT t FROM Task t WHERE t.project.id = :projectId ORDER BY t.id", Task.class)
        .setParameter("projectId", projectId)
        .getResultList();
    }

    public boolean create(Integer projectId, String name, String description) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название задачи обязательно");
        }

        Project project = entityManager.find(Project.class, projectId);
        if (project == null) {
            return false;
        }

        Task task = new Task(name.strip(), description, project);
        entityManager.persist(task);
        return true;
    }
}

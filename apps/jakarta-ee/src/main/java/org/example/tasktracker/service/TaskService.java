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

    public Task findById(Integer id) {
        return entityManager.find(Task.class, id);
    }

    public Integer update(Integer id, String name, String description, boolean completed) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название задачи обязательно");
        }
        Task task = entityManager.find(Task.class, id);
        if (task == null) {
            return null;
        }

        task.setName(name.strip());
        task.setDescription(description);
        task.setCompleted(completed);
        return task.getProject().getId();
    }

    public Integer updateCompleted(Integer id, boolean completed) {
        Task task = entityManager.find(Task.class, id);
        if (task == null) {
            return null;
        }

        task.setCompleted(completed);

        Integer projectId = task.getProject().getId();
        return projectId;
    }

    public Integer delete(Integer id) {
        Task task = entityManager.find(Task.class, id);
        if (task == null) {
            return null;
        }

        Integer projectId = task.getProject().getId();
        entityManager.remove(task);
        return projectId;
    }
}

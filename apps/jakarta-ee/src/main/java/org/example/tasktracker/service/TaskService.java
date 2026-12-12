package org.example.tasktracker.service;

import java.util.List;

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
}

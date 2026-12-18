package org.example.tasktracker.api.dto;

import com.fasterxml.jackson.annotation.JsonRootName;
import org.example.tasktracker.model.Task;

@JsonRootName("task")
public record TaskDto(
        Integer id,
        String name,
        String description,
        boolean completed,
        Integer projectId,
        String projectName) {
    public static TaskDto from(Task task) {
        return new TaskDto(
                task.getId(),
                task.getName(),
                task.getDescription(),
                task.isCompleted(),
                task.getProject().getId(),
                task.getProject().getName());
    }
}

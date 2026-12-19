package org.example.tasktracker.api.dto;

import com.fasterxml.jackson.annotation.JsonRootName;
import org.example.tasktracker.model.Project;

@JsonRootName("project")
public record ProjectDto(
        Integer id,
        String name,
        String description,
        boolean inbox) {
    public static ProjectDto from(Project project) {
        return new ProjectDto(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.isInbox());
    }
}

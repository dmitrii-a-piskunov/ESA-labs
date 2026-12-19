package org.example.tasktracker.api.dto;

import com.fasterxml.jackson.annotation.JsonRootName;

@JsonRootName("project")
public record ProjectRequest(
        String name,
        String description) {
}

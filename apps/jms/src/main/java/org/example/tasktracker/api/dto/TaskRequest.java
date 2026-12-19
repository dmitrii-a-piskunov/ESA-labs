package org.example.tasktracker.api.dto;

import com.fasterxml.jackson.annotation.JsonRootName;

@JsonRootName("task")
public record TaskRequest(
        String name,
        String description,
        Boolean completed) {
}

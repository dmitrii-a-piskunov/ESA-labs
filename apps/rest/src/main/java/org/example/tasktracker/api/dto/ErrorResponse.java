package org.example.tasktracker.api.dto;

import com.fasterxml.jackson.annotation.JsonRootName;

@JsonRootName("error")
public record ErrorResponse(
        int status,
        String error,
        String message) {
}

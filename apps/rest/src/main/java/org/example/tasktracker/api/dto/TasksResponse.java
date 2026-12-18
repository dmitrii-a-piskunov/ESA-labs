package org.example.tasktracker.api.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;
import tools.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;

@JsonRootName("tasks")
public record TasksResponse(
        Integer projectId,
        String projectName,
        @JsonProperty("tasks")
        @JacksonXmlElementWrapper(useWrapping = false)
        @JacksonXmlProperty(localName = "task")
        List<TaskDto> tasks) {
}

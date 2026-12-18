package org.example.tasktracker.api.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;
import tools.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;

@JsonRootName("projects")
public record ProjectsResponse(
        @JsonProperty("projects")
        @JacksonXmlElementWrapper(useWrapping = false)
        @JacksonXmlProperty(localName = "project")
        List<ProjectDto> projects) {
}

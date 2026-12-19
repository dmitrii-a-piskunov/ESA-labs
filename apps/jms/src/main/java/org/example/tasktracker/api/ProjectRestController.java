package org.example.tasktracker.api;

import java.net.URI;
import java.util.List;

import org.example.tasktracker.api.dto.ProjectDto;
import org.example.tasktracker.api.dto.ProjectRequest;
import org.example.tasktracker.api.dto.ProjectsResponse;
import org.example.tasktracker.model.Project;
import org.example.tasktracker.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping(
        value = "/api/projects",
        produces = {MediaType.APPLICATION_XML_VALUE, MediaType.APPLICATION_JSON_VALUE})
public class ProjectRestController {
    private final ProjectService projectService;

    public ProjectRestController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public ProjectsResponse listProjects() {
        List<ProjectDto> projects = projectService.findAll().stream()
                .map(ProjectDto::from)
                .toList();
        return new ProjectsResponse(projects);
    }

    @GetMapping("/{id}")
    public ProjectDto getProject(@PathVariable Integer id) {
        Project project = projectService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Проект не найден"));
        return ProjectDto.from(project);
    }

    @PostMapping(consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<ProjectDto> createProject(@RequestBody ProjectRequest request) {
        Project created = projectService.create(request.name(), request.description());
        return ResponseEntity
                .created(URI.create("/api/projects/" + created.getId()))
                .body(ProjectDto.from(created));
    }

    @PutMapping(
            value = "/{id}",
            consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ProjectDto updateProject(
            @PathVariable Integer id,
            @RequestBody ProjectRequest request) {
        Project updated = projectService.updateProject(id, request.name(), request.description())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Проект не найден"));
        return ProjectDto.from(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProject(@PathVariable Integer id) {
        ProjectService.DeleteResult result = projectService.delete(id);
        return switch (result) {
            case NOT_FOUND -> throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Проект не найден");
            case PROTECTED -> throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Проект «Входящие» удалить нельзя");
            case DELETED -> ResponseEntity.noContent().build();
        };
    }
}

package org.example.tasktracker.api;

import java.net.URI;
import java.util.List;

import org.example.tasktracker.api.dto.TaskDto;
import org.example.tasktracker.api.dto.TaskRequest;
import org.example.tasktracker.api.dto.TasksResponse;
import org.example.tasktracker.model.Project;
import org.example.tasktracker.model.Task;
import org.example.tasktracker.service.ProjectService;
import org.example.tasktracker.service.TaskService;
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
        value = "/api",
        produces = {MediaType.APPLICATION_XML_VALUE, MediaType.APPLICATION_JSON_VALUE})
public class TaskRestController {
    private final ProjectService projectService;
    private final TaskService taskService;

    public TaskRestController(ProjectService projectService, TaskService taskService) {
        this.projectService = projectService;
        this.taskService = taskService;
    }

    @GetMapping("/projects/{projectId}/tasks")
    public TasksResponse listTasks(@PathVariable Integer projectId) {
        Project project = projectService.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Проект не найден"));
        List<TaskDto> tasks = taskService.findByProjectId(projectId).stream()
                .map(TaskDto::from)
                .toList();
        return new TasksResponse(project.getId(), project.getName(), tasks);
    }

    @GetMapping("/tasks/{id}")
    public TaskDto getTask(@PathVariable Integer id) {
        Task task = taskService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Задача не найдена"));
        return TaskDto.from(task);
    }

    @PostMapping(
            value = "/projects/{projectId}/tasks",
            consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<TaskDto> createTask(
            @PathVariable Integer projectId,
            @RequestBody TaskRequest request) {
        Task created = taskService.createTask(projectId, request.name(), request.description())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Проект не найден"));
        return ResponseEntity
                .created(URI.create("/api/tasks/" + created.getId()))
                .body(TaskDto.from(created));
    }

    @PutMapping(
            value = "/tasks/{id}",
            consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public TaskDto updateTask(
            @PathVariable Integer id,
            @RequestBody TaskRequest request) {
        boolean completed = Boolean.TRUE.equals(request.completed());
        Task updated = taskService.updateTask(id, request.name(), request.description(), completed)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Задача не найдена"));
        return TaskDto.from(updated);
    }

    @DeleteMapping("/tasks/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Integer id) {
        Integer projectId = taskService.delete(id);
        if (projectId == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Задача не найдена");
        }
        return ResponseEntity.noContent().build();
    }
}

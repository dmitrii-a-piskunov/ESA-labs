package org.example.tasktracker.web;

import org.example.tasktracker.model.Project;
import org.example.tasktracker.model.Task;
import org.example.tasktracker.service.ProjectService;
import org.example.tasktracker.service.TaskService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class TaskController {
    private final ProjectService projectService;
    private final TaskService taskService;

    public TaskController(ProjectService projectService, TaskService taskService) {
        this.projectService = projectService;
        this.taskService = taskService;
    }

    @GetMapping("/projects/{projectId}/tasks")
    public String listTasks(@PathVariable Integer projectId, Model model) {
        Project project = projectService.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Проект не найден"));
        model.addAttribute("project", project);
        model.addAttribute("tasks", taskService.findByProjectId(projectId));
        model.addAttribute("projects", projectService.findAll());
        return "tasks";
    }

    @GetMapping("/projects/{projectId}/tasks/new")
    public String newTask(@PathVariable Integer projectId, Model model) {
        Project project = projectService.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Проект не найден"));
        model.addAttribute("project", project);
        return "task-new";
    }

    @PostMapping("/projects/{projectId}/tasks")
    public String createTask(
            @PathVariable Integer projectId,
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "description", defaultValue = "") String description,
            Model model) {
        Project project = projectService.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Проект не найден"));
        try {
            taskService.create(projectId, name, description);
        } catch (IllegalArgumentException e) {
            model.addAttribute("project", project);
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("name", name);
            model.addAttribute("description", description);
            return "task-new";
        }
        return "redirect:/projects/" + projectId + "/tasks";
    }

    @GetMapping("/tasks/{id}/edit")
    public String editTask(@PathVariable Integer id, Model model) {
        Task task = taskService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Задача не найдена"));
        model.addAttribute("taskId", task.getId());
        model.addAttribute("projectId", task.getProject().getId());
        model.addAttribute("name", task.getName());
        model.addAttribute("description", task.getDescription());
        model.addAttribute("completed", task.isCompleted());
        return "task-edit";
    }

    @PostMapping("/tasks/{id}/edit")
    public String updateTask(
            @PathVariable Integer id,
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "description", defaultValue = "") String description,
            @RequestParam(name = "completed", defaultValue = "false") boolean completed,
            Model model) {
        Integer projectId;
        try {
            projectId = taskService.update(id, name, description, completed);
        } catch (IllegalArgumentException e) {
            Task task = taskService.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Задача не найдена"));
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("taskId", id);
            model.addAttribute("projectId", task.getProject().getId());
            model.addAttribute("name", name);
            model.addAttribute("description", description);
            model.addAttribute("completed", completed);
            return "task-edit";
        }
        if (projectId == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Задача не найдена");
        }
        return "redirect:/projects/" + projectId + "/tasks";
    }

    @PostMapping("/tasks/{id}/completed")
    public String updateTaskCompleted(@PathVariable Integer id, @RequestParam(name = "completed") boolean completed) {
        Integer projectId = taskService.updateCompleted(id, completed);
        if (projectId == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Задача не найдена");
        }
        return "redirect:/projects/" + projectId + "/tasks";
    }

    @GetMapping("/tasks/{id}/delete")
    public String confirmDeleteTask(@PathVariable Integer id, Model model) {
        Task task = taskService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Задача не найдена"));
        model.addAttribute("task", task);
        model.addAttribute("projectId", task.getProject().getId());
        return "task-delete";
    }

    @PostMapping("/tasks/{id}/delete")
    public String deleteTask(@PathVariable Integer id) {
        Integer projectId = taskService.delete(id);
        if (projectId == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Задача не найдена");
        }
        return "redirect:/projects/" + projectId + "/tasks";
    }
}

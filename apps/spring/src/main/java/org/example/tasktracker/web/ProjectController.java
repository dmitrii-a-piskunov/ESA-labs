package org.example.tasktracker.web;

import org.example.tasktracker.model.Project;
import org.example.tasktracker.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class ProjectController {
    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/projects";
    }

    @GetMapping("/projects")
    public String listProjects(Model model) {
        var projects = projectService.findAll();
        model.addAttribute("projects", projects);
        return "projects";
    }

    @GetMapping("/projects/new")
    public String newProject() {
        return "project-new";
    }

    @PostMapping("/projects")
    public String createProject(
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "description", defaultValue = "") String description,
            Model model) {
        try {
            projectService.create(name, description);
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("name", name);
            model.addAttribute("description", description);
            return "project-new";
        }
        return "redirect:/projects";
    }

    @GetMapping("/projects/{id}/edit")
    public String editProject(@PathVariable Integer id, Model model) {
        Project project = projectService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Проект не найден"));
        model.addAttribute("projectId", project.getId());
        model.addAttribute("name", project.getName());
        model.addAttribute("description", project.getDescription());
        return "project-edit";
    }

    @PostMapping("/projects/{id}/edit")
    public String updateProject(
            @PathVariable Integer id,
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "description", defaultValue = "") String description,
            Model model) {
        boolean updated;
        try {
            updated = projectService.update(id, name, description);
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("projectId", id);
            model.addAttribute("name", name);
            model.addAttribute("description", description);
            return "project-edit";
        }
        if (!updated) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Проект не найден");
        }
        return "redirect:/projects";
    }

    @GetMapping("/projects/{id}/delete")
    public String confirmDeleteProject(@PathVariable Integer id, Model model) {
        Project project = projectService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Проект не найден"));
        if (project.isInbox()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Проект «Входящие» удалить нельзя");
        }
        model.addAttribute("project", project);
        return "project-delete";
    }

    @PostMapping("/projects/{id}/delete")
    public String deleteProject(@PathVariable Integer id) {
        ProjectService.DeleteResult result = projectService.delete(id);
        return switch (result) {
            case NOT_FOUND -> throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Проект не найден");
            case PROTECTED -> throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Проект «Входящие» удалить нельзя");
            case DELETED -> "redirect:/projects";
        };
    }
}

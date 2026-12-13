package org.example.tasktracker.web;

import org.example.tasktracker.service.ProjectService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ProjectController {
    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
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
}

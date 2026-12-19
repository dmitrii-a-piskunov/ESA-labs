package org.example.tasktracker.web;

import org.example.tasktracker.repository.AuditLogRepository;
import org.example.tasktracker.service.ProjectService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuditLogController {
    private final AuditLogRepository auditLogRepository;
    private final ProjectService projectService;

    public AuditLogController(AuditLogRepository auditLogRepository, ProjectService projectService) {
        this.auditLogRepository = auditLogRepository;
        this.projectService = projectService;
    }

    @GetMapping("/audit")
    public String listAuditLogs(Model model) {
        model.addAttribute("projects", projectService.findAll());
        model.addAttribute("logs", auditLogRepository.findAllByOrderByChangedAtDescIdDesc());
        model.addAttribute("activeNav", "audit");
        return "audit";
    }
}

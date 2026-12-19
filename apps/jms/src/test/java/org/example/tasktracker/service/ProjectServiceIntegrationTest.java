package org.example.tasktracker.service;

import org.example.tasktracker.model.Project;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = "spring.jms.listener.auto-startup=false")
@EnabledIfSystemProperty(named = "verify.postgres", matches = "true")
class ProjectServiceIntegrationTest {
    @Autowired
    private ProjectService projectService;

    @Test
    void returnsProjectsOrderedById() {
        var projects = projectService.findAll();

        assertThat(projects).extracting(Project::getName).contains("Входящие", "Учеба");
        assertThat(projects).extracting(Project::getId).isSorted();
    }
}

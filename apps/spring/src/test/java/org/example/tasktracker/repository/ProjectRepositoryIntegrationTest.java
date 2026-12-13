package org.example.tasktracker.repository;

import org.example.tasktracker.model.Project;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@EnabledIfSystemProperty(named = "verify.postgres", matches = "true")
class ProjectRepositoryIntegrationTest {
    @Autowired
    private ProjectRepository projectRepository;

    @Test
    void readsInboxFromPostgres() {
        assertThat(projectRepository.findAll())
                .anySatisfy(project -> {
                    assertThat(project.getId()).isPositive();
                    assertThat(project.getName()).isEqualTo("Входящие");
                    assertThat(project.isInbox()).isTrue();
                });
    }
}

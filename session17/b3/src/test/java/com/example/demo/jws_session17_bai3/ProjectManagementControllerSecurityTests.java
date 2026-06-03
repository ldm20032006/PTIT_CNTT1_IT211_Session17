package com.example.demo.jws_session17_bai3;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class ProjectManagementControllerSecurityTests {

    @Autowired
    private ProjectManagementController controller;

    @Autowired
    private TaskService taskService;

    private UUID developerTaskId;
    private UUID testerTaskId;

    @BeforeEach
    void setUp() {
        developerTaskId = UUID.randomUUID();
        testerTaskId = UUID.randomUUID();

        taskService.saveTaskAuthorizationInfo(developerTaskId, "developer", "creator");
        taskService.saveTaskAuthorizationInfo(testerTaskId, "tester", "tester");
    }

    @Test
    @WithMockUser(roles = "PO")
    void poCanCreateProject() {
        assertDoesNotThrow(controller::createProject);
    }

    @Test
    @WithMockUser(roles = "SM")
    void nonPoCannotCreateProject() {
        assertThrows(AccessDeniedException.class, controller::createProject);
    }

    @Test
    @WithMockUser(roles = "SM")
    void smCanManageSprint() {
        assertDoesNotThrow(() -> controller.manageSprint(UUID.randomUUID()));
    }

    @Test
    @WithMockUser(roles = "PO")
    void nonSmCannotManageSprint() {
        assertThrows(AccessDeniedException.class, () -> controller.manageSprint(UUID.randomUUID()));
    }

    @Test
    @WithMockUser(username = "developer", roles = "DEV")
    void developerCanUpdateOwnTaskStatus() {
        assertDoesNotThrow(() -> controller.updateTaskStatus(developerTaskId));
    }

    @Test
    @WithMockUser(username = "tester", roles = "QA")
    void testerCanUpdateOwnTaskStatus() {
        assertDoesNotThrow(() -> controller.updateTaskStatus(testerTaskId));
    }

    @Test
    @WithMockUser(username = "other", roles = "DEV")
    void developerCannotUpdateAnotherUsersTaskStatus() {
        assertThrows(AccessDeniedException.class, () -> controller.updateTaskStatus(developerTaskId));
    }

    @Test
    @WithMockUser(username = "creator", roles = "DEV")
    void creatorCanDeleteTask() {
        assertDoesNotThrow(() -> controller.deleteTask(developerTaskId));
    }

    @Test
    @WithMockUser(username = "po", roles = "PO")
    void poCanDeleteTask() {
        assertDoesNotThrow(() -> controller.deleteTask(developerTaskId));
    }

    @Test
    @WithMockUser(username = "other", roles = "DEV")
    void nonCreatorCannotDeleteTask() {
        assertThrows(AccessDeniedException.class, () -> controller.deleteTask(developerTaskId));
    }
}

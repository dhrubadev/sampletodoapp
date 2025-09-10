package com.todoapp.integration;

import com.todoapp.model.Task;
import com.todoapp.repository.TaskRepository;
import com.todoapp.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class QuickTaskEntryIntegrationTest {

    @Autowired
    private TaskService taskService;

    @Autowired
    private TaskRepository taskRepository;

    @Test
    void shouldCompleteQuickTaskEntryFlow() {
        // Given - User wants to create a task quickly
        String taskTitle = "Complete integration test";
        
        // When - User creates task through service
        Task createdTask = taskService.createQuickTask(taskTitle);
        
        // Then - Task should be persisted with correct defaults
        assertNotNull(createdTask.getId());
        assertEquals(taskTitle, createdTask.getTitle());
        assertEquals("PENDING", createdTask.getStatus());
        assertEquals("MEDIUM", createdTask.getPriority());
        assertNotNull(createdTask.getCreatedAt());
        
        // And - Task should be retrievable from database
        Task retrievedTask = taskRepository.findById(createdTask.getId()).orElse(null);
        assertNotNull(retrievedTask);
        assertEquals(createdTask.getTitle(), retrievedTask.getTitle());
        assertEquals(createdTask.getStatus(), retrievedTask.getStatus());
        
        // And - Task should appear in all tasks list
        assertTrue(taskService.getAllTasks().contains(retrievedTask));
    }

    @Test
    void shouldHandleMultipleQuickTaskCreation() {
        // Given - User creates multiple tasks
        String task1 = "First task";
        String task2 = "Second task";
        
        // When - Creating tasks in sequence
        Task createdTask1 = taskService.createQuickTask(task1);
        Task createdTask2 = taskService.createQuickTask(task2);
        
        // Then - Both tasks should exist and be ordered by creation time
        assertEquals(2, taskService.getAllTasks().size());
        assertNotEquals(createdTask1.getId(), createdTask2.getId());
        
        // Most recent task should be first (ordered by created_at desc)
        assertEquals(task2, taskService.getAllTasks().get(0).getTitle());
        assertEquals(task1, taskService.getAllTasks().get(1).getTitle());
    }
}

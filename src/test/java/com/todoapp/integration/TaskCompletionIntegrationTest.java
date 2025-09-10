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
class TaskCompletionIntegrationTest {

    @Autowired
    private TaskService taskService;

    @Autowired
    private TaskRepository taskRepository;
    @Test
    void shouldCompleteTaskCompletionFlow() {
        // Given - User creates a task
        String taskTitle = "Complete this integration test";
        Task createdTask = taskService.createQuickTask(taskTitle);
        assertEquals("PENDING", createdTask.getStatus());
        
        // When - User marks task as complete
        Task completedTask = taskService.completeTask(createdTask.getId());
        
        // Then - Task should be marked as completed in database
        assertEquals("COMPLETED", completedTask.getStatus());
        assertNotNull(completedTask.getUpdatedAt());
        
        // And - Task should be retrievable as completed from database
        Task retrievedTask = taskRepository.findById(createdTask.getId()).orElse(null);
        assertNotNull(retrievedTask);
        assertEquals("COMPLETED", retrievedTask.getStatus());
        
        // And - Task should appear in completed tasks list
        assertTrue(taskService.getTasksByStatus(Task.TaskStatus.COMPLETED).contains(retrievedTask));
        assertFalse(taskService.getTasksByStatus(Task.TaskStatus.PENDING).contains(retrievedTask));
    }

    @Test
    void shouldToggleTaskCompletionFlow() {
        // Given - User creates a task
        String taskTitle = "Toggle this task";
        Task createdTask = taskService.createQuickTask(taskTitle);
        assertEquals("PENDING", createdTask.getStatus());
        
        // When - User toggles task to completed
        Task toggledTask = taskService.toggleTaskCompletion(createdTask.getId());
        
        // Then - Task should be completed
        assertEquals("COMPLETED", toggledTask.getStatus());
        
        // When - User toggles task back to pending
        Task toggledBackTask = taskService.toggleTaskCompletion(createdTask.getId());
        
        // Then - Task should be pending again
        assertEquals("PENDING", toggledBackTask.getStatus());
        
        // And - Database should reflect the current state
        Task finalTask = taskRepository.findById(createdTask.getId()).orElse(null);
        assertNotNull(finalTask);
        assertEquals("PENDING", finalTask.getStatus());
    }

    @Test
    void shouldHandleMultipleTaskCompletions() {
        // Given - User creates multiple tasks
        Task task1 = taskService.createQuickTask("First task");
        Task task2 = taskService.createQuickTask("Second task");
        Task task3 = taskService.createQuickTask("Third task");
        
        // When - User completes some tasks
        taskService.completeTask(task1.getId());
        taskService.completeTask(task3.getId());
        
        // Then - Completed and pending tasks should be correctly categorized
        assertEquals(2, taskService.getTasksByStatus(Task.TaskStatus.COMPLETED).size());
        assertEquals(1, taskService.getTasksByStatus(Task.TaskStatus.PENDING).size());
        
        // And - All tasks should still be in the complete list
        assertEquals(3, taskService.getAllTasks().size());
    }

    @Test
    void shouldPreventCompletingAlreadyCompletedTask() {
        // Given - User creates and completes a task
        Task task = taskService.createQuickTask("Already completed task");
        taskService.completeTask(task.getId());
        
        // When & Then - Trying to complete again should throw exception
        assertThrows(IllegalStateException.class, () -> {
            taskService.completeTask(task.getId());
        });
        
        // And - Task should remain completed
        Task retrievedTask = taskRepository.findById(task.getId()).orElse(null);
        assertNotNull(retrievedTask);
        assertEquals("COMPLETED", retrievedTask.getStatus());
    }

    @Test
    void shouldHandleNonExistentTaskCompletion() {
        // Given - Non-existent task ID
        Long nonExistentId = 999999L;
        
        // When & Then - Should throw exception for both completion methods
        assertThrows(IllegalArgumentException.class, () -> {
            taskService.completeTask(nonExistentId);
        });
        
        assertThrows(IllegalArgumentException.class, () -> {
            taskService.toggleTaskCompletion(nonExistentId);
        });
    }
}

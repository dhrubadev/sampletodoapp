package com.todoapp.integration;

import com.todoapp.model.Task;
import com.todoapp.repository.TaskRepository;
import com.todoapp.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class TaskDetailsIntegrationTest {

    @Autowired
    private TaskService taskService;

    @Autowired
    private TaskRepository taskRepository;

    @Test
    void shouldCompleteTaskDetailsFlow() {
        // Given - User creates a basic task
        String taskTitle = "Task with details to add";
        Task createdTask = taskService.createQuickTask(taskTitle);
        
        // When - User adds description
        String description = "This is a detailed description of what needs to be done";
        Task taskWithDescription = taskService.updateTaskDescription(createdTask.getId(), description);
        
        // Then - Task should have description in database
        assertEquals(description, taskWithDescription.getDescription());
        
        // When - User updates priority
        Task taskWithPriority = taskService.updateTaskPriority(createdTask.getId(), Task.TaskPriority.HIGH);
        
        // Then - Task should have HIGH priority
        assertEquals("HIGH", taskWithPriority.getPriority());
        
        // When - User adds tags
        String[] tags = {"work", "urgent", "meeting"};
        Task taskWithTags = taskService.addTagsToTask(createdTask.getId(), tags);
        
        // Then - Task should have all tags
        assertEquals(3, taskWithTags.getTags().size());
        assertTrue(taskWithTags.getTags().contains("work"));
        assertTrue(taskWithTags.getTags().contains("urgent"));
        assertTrue(taskWithTags.getTags().contains("meeting"));
        
        // And - All changes should be persisted in database
        Task retrievedTask = taskRepository.findById(createdTask.getId()).orElse(null);
        assertNotNull(retrievedTask);
        assertEquals(description, retrievedTask.getDescription());
        assertEquals("HIGH", retrievedTask.getPriority());
        assertEquals(3, retrievedTask.getTags().size());
    }

    @Test
    void shouldUpdateAllTaskDetailsAtOnce() {
        // Given - User creates a basic task
        Task task = taskService.createQuickTask("Task for bulk update");
        
        // When - User updates all details at once
        String description = "Complete description with all requirements";
        Task.TaskPriority priority = Task.TaskPriority.HIGH;
        String[] tags = {"important", "deadline", "client"};
        
        Task updatedTask = taskService.updateTaskDetails(task.getId(), description, priority, tags);
        
        // Then - All details should be updated
        assertEquals(description, updatedTask.getDescription());
        assertEquals("HIGH", updatedTask.getPriority());
        assertEquals(3, updatedTask.getTags().size());
        assertTrue(updatedTask.getTags().contains("important"));
        assertTrue(updatedTask.getTags().contains("deadline"));
        assertTrue(updatedTask.getTags().contains("client"));
        
        // And - Changes should be persisted
        Task retrievedTask = taskRepository.findById(task.getId()).orElse(null);
        assertNotNull(retrievedTask);
        assertEquals(description, retrievedTask.getDescription());
        assertEquals("HIGH", retrievedTask.getPriority());
        assertEquals(3, retrievedTask.getTags().size());
    }

    @Test
    void shouldHandleTagManagement() {
        // Given - User creates a task with initial tags
        Task task = taskService.createQuickTask("Task for tag management");
        String[] initialTags = {"work", "urgent", "meeting", "client"};
        task = taskService.addTagsToTask(task.getId(), initialTags);
        
        // When - User removes some tags
        String[] tagsToRemove = {"urgent", "meeting"};
        Task taskAfterRemoval = taskService.removeTagsFromTask(task.getId(), tagsToRemove);
        
        // Then - Specified tags should be removed
        assertEquals(2, taskAfterRemoval.getTags().size());
        assertTrue(taskAfterRemoval.getTags().contains("work"));
        assertTrue(taskAfterRemoval.getTags().contains("client"));
        assertFalse(taskAfterRemoval.getTags().contains("urgent"));
        assertFalse(taskAfterRemoval.getTags().contains("meeting"));
        
        // When - User adds new tags
        String[] newTags = {"priority", "review"};
        Task taskWithNewTags = taskService.addTagsToTask(task.getId(), newTags);
        
        // Then - New tags should be added to existing ones
        assertEquals(4, taskWithNewTags.getTags().size());
        assertTrue(taskWithNewTags.getTags().contains("work"));
        assertTrue(taskWithNewTags.getTags().contains("client"));
        assertTrue(taskWithNewTags.getTags().contains("priority"));
        assertTrue(taskWithNewTags.getTags().contains("review"));
    }

    @Test
    void shouldHandleEmptyAndNullValues() {
        // Given - User creates a task
        Task task = taskService.createQuickTask("Task for null/empty test");
        
        // When - User sets empty description
        Task taskWithEmptyDesc = taskService.updateTaskDescription(task.getId(), "");
        
        // Then - Description should be empty
        assertEquals("", taskWithEmptyDesc.getDescription());
        
        // When - User sets null description
        Task taskWithNullDesc = taskService.updateTaskDescription(task.getId(), null);
        
        // Then - Description should be null
        assertNull(taskWithNullDesc.getDescription());
        
        // When - User adds empty tags array
        Task taskWithEmptyTags = taskService.addTagsToTask(task.getId(), new String[]{});
        
        // Then - No tags should be added
        assertTrue(taskWithEmptyTags.getTags().isEmpty());
    }

    @Test
    void shouldPreserveTaskDetailsAcrossCompletion() {
        // Given - User creates a task with full details
        Task task = taskService.createQuickTask("Task to complete with details");
        String description = "Important task with description";
        String[] tags = {"work", "important"};
        
        task = taskService.updateTaskDetails(task.getId(), description, Task.TaskPriority.HIGH, tags);
        
        // When - User completes the task
        Task completedTask = taskService.completeTask(task.getId());
        
        // Then - Task details should be preserved
        assertEquals("COMPLETED", completedTask.getStatus());
        assertEquals(description, completedTask.getDescription());
        assertEquals("HIGH", completedTask.getPriority());
        assertEquals(2, completedTask.getTags().size());
        
        // When - User reopens the task
        Task reopenedTask = taskService.toggleTaskCompletion(task.getId());
        
        // Then - All details should still be preserved
        assertEquals("PENDING", reopenedTask.getStatus());
        assertEquals(description, reopenedTask.getDescription());
        assertEquals("HIGH", reopenedTask.getPriority());
        assertEquals(2, reopenedTask.getTags().size());
    }
}

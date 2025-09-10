package com.todoapp.integration;

import com.todoapp.model.Task;
import com.todoapp.repository.TaskRepository;
import com.todoapp.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Transactional
class WorkPersonalSeparationIntegrationTest {

    @Autowired
    private TaskService taskService;

    @Autowired
    private TaskRepository taskRepository;

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();
    }

    @Test
    void shouldCreateAndPersistTasksWithCategories() {
        // Given - User creates tasks in different categories
        Task workTask = taskService.createTaskWithCategory("Complete project", "Work");
        Task personalTask = taskService.createTaskWithCategory("Buy groceries", "Personal");
        Task educationTask = taskService.createTaskWithCategory("Study Java", "Education");
        
        // When - Tasks are persisted to database
        Task persistedWorkTask = taskRepository.findById(workTask.getId()).orElse(null);
        Task persistedPersonalTask = taskRepository.findById(personalTask.getId()).orElse(null);
        Task persistedEducationTask = taskRepository.findById(educationTask.getId()).orElse(null);
        
        // Then - All tasks should be persisted with correct categories
        assertNotNull(persistedWorkTask);
        assertEquals("Work", persistedWorkTask.getCategory());
        assertEquals("Complete project", persistedWorkTask.getTitle());
        
        assertNotNull(persistedPersonalTask);
        assertEquals("Personal", persistedPersonalTask.getCategory());
        assertEquals("Buy groceries", persistedPersonalTask.getTitle());
        
        assertNotNull(persistedEducationTask);
        assertEquals("Education", persistedEducationTask.getCategory());
        assertEquals("Study Java", persistedEducationTask.getTitle());
    }

    @Test
    void shouldFilterTasksByCategoryFromDatabase() {
        // Given - User has tasks in multiple categories
        taskService.createTaskWithCategory("Work task 1", "Work");
        taskService.createTaskWithCategory("Work task 2", "Work");
        taskService.createTaskWithCategory("Personal task 1", "Personal");
        taskService.createTaskWithCategory("Personal task 2", "Personal");
        taskService.createTaskWithCategory("Health task", "Health");
        
        // When - User filters by Work category
        List<Task> workTasks = taskService.getTasksByCategory("Work");
        
        // Then - Only work tasks should be retrieved from database
        assertEquals(2, workTasks.size());
        assertTrue(workTasks.stream().allMatch(task -> "Work".equals(task.getCategory())));
        assertTrue(workTasks.stream().anyMatch(task -> "Work task 1".equals(task.getTitle())));
        assertTrue(workTasks.stream().anyMatch(task -> "Work task 2".equals(task.getTitle())));
        
        // When - User filters by Personal category
        List<Task> personalTasks = taskService.getTasksByCategory("Personal");
        
        // Then - Only personal tasks should be retrieved
        assertEquals(2, personalTasks.size());
        assertTrue(personalTasks.stream().allMatch(task -> "Personal".equals(task.getCategory())));
    }

    @Test
    void shouldUpdateTaskCategoryInDatabase() {
        // Given - User has a task in Personal category
        Task task = taskService.createTaskWithCategory("Review documents", "Personal");
        assertEquals("Personal", task.getCategory());
        
        // When - User changes category to Work
        Task updatedTask = taskService.updateTaskCategory(task.getId(), "Work");
        
        // Then - Database should reflect the category change
        Task persistedTask = taskRepository.findById(task.getId()).orElse(null);
        assertNotNull(persistedTask);
        assertEquals("Work", persistedTask.getCategory());
        assertEquals("Work", updatedTask.getCategory());
        assertNotNull(persistedTask.getUpdatedAt());
    }

    @Test
    void shouldNormalizeCategoryNamesInDatabase() {
        // Given - User creates tasks with various category formats
        Task task1 = taskService.createTaskWithCategory("Task 1", "work");
        Task task2 = taskService.createTaskWithCategory("Task 2", "WORK");
        Task task3 = taskService.createTaskWithCategory("Task 3", " Work ");
        Task task4 = taskService.createTaskWithCategory("Task 4", "personal");
        
        // When - Tasks are persisted
        Task persistedTask1 = taskRepository.findById(task1.getId()).orElse(null);
        Task persistedTask2 = taskRepository.findById(task2.getId()).orElse(null);
        Task persistedTask3 = taskRepository.findById(task3.getId()).orElse(null);
        Task persistedTask4 = taskRepository.findById(task4.getId()).orElse(null);
        
        // Then - Categories should be normalized in database
        assertEquals("Work", persistedTask1.getCategory());
        assertEquals("Work", persistedTask2.getCategory());
        assertEquals("Work", persistedTask3.getCategory());
        assertEquals("Personal", persistedTask4.getCategory());
        
        // And - Should be grouped together when filtering
        List<Task> workTasks = taskService.getTasksByCategory("Work");
        assertEquals(3, workTasks.size());
    }

    @Test
    void shouldRetrieveAllCategoriesFromDatabase() {
        // Given - User has tasks in various categories
        taskService.createTaskWithCategory("Work task", "Work");
        taskService.createTaskWithCategory("Personal task", "Personal");
        taskService.createTaskWithCategory("Study task", "Education");
        taskService.createTaskWithCategory("Health task", "Health");
        taskService.createTaskWithCategory("Shopping task", "Shopping");
        
        // When - System retrieves all categories from database
        List<String> categories = taskService.getAllCategories();
        
        // Then - All unique categories should be returned
        assertEquals(5, categories.size());
        assertTrue(categories.contains("Work"));
        assertTrue(categories.contains("Personal"));
        assertTrue(categories.contains("Education"));
        assertTrue(categories.contains("Health"));
        assertTrue(categories.contains("Shopping"));
    }

    @Test
    void shouldCountTasksByCategoryFromDatabase() {
        // Given - User has tasks distributed across categories
        taskService.createTaskWithCategory("Work task 1", "Work");
        taskService.createTaskWithCategory("Work task 2", "Work");
        taskService.createTaskWithCategory("Work task 3", "Work");
        taskService.createTaskWithCategory("Personal task 1", "Personal");
        taskService.createTaskWithCategory("Personal task 2", "Personal");
        taskService.createTaskWithCategory("Health task", "Health");
        
        // When - System counts tasks by category from database
        Map<String, Long> categoryCounts = taskService.getTaskCountByCategory();
        
        // Then - Correct counts should be returned
        assertEquals(3, categoryCounts.get("Work").longValue());
        assertEquals(2, categoryCounts.get("Personal").longValue());
        assertEquals(1, categoryCounts.get("Health").longValue());
    }

    @Test
    void shouldCountPendingTasksByCategoryFromDatabase() {
        // Given - User has tasks with mixed completion status
        Task workTask1 = taskService.createTaskWithCategory("Work task 1", "Work");
        Task workTask2 = taskService.createTaskWithCategory("Work task 2", "Work");
        Task workTask3 = taskService.createTaskWithCategory("Work task 3", "Work");
        Task personalTask1 = taskService.createTaskWithCategory("Personal task 1", "Personal");
        Task personalTask2 = taskService.createTaskWithCategory("Personal task 2", "Personal");
        
        // Complete some tasks
        taskService.completeTask(workTask3.getId());
        taskService.completeTask(personalTask2.getId());
        
        // When - System counts pending tasks by category from database
        Map<String, Long> pendingCounts = taskService.getPendingTaskCountByCategory();
        
        // Then - Only pending task counts should be returned
        assertEquals(2, pendingCounts.get("Work").longValue());
        assertEquals(1, pendingCounts.get("Personal").longValue());
    }

    @Test
    void shouldUpdateTaskDetailsWithCategoryInDatabase() {
        // Given - User has a task
        Task task = taskService.createTaskWithCategory("Multi-update task", "Personal");
        
        // When - User updates all details including category
        Task updatedTask = taskService.updateTaskDetailsWithCategory(
            task.getId(),
            "Updated description for work",
            Task.TaskPriority.HIGH,
            new String[]{"urgent", "important"},
            "Work"
        );
        
        // Then - All changes should be persisted in database
        Task persistedTask = taskRepository.findById(task.getId()).orElse(null);
        assertNotNull(persistedTask);
        assertEquals("Updated description for work", persistedTask.getDescription());
        assertEquals("HIGH", persistedTask.getPriority());
        assertEquals("Work", persistedTask.getCategory());
        assertEquals(2, persistedTask.getTags().size());
        assertTrue(persistedTask.getTags().contains("urgent"));
        assertTrue(persistedTask.getTags().contains("important"));
    }

    @Test
    void shouldHandleQuickTasksWithDefaultCategory() {
        // Given - User creates quick tasks without specifying category
        Task quickTask1 = taskService.createQuickTask("Quick task 1");
        Task quickTask2 = taskService.createQuickTask("Quick task 2");
        
        // When - Tasks are persisted
        Task persistedTask1 = taskRepository.findById(quickTask1.getId()).orElse(null);
        Task persistedTask2 = taskRepository.findById(quickTask2.getId()).orElse(null);
        
        // Then - Should have default "Personal" category
        assertNotNull(persistedTask1);
        assertEquals("Personal", persistedTask1.getCategory());
        assertNotNull(persistedTask2);
        assertEquals("Personal", persistedTask2.getCategory());
        
        // And - Should appear in Personal category filter
        List<Task> personalTasks = taskService.getTasksByCategory("Personal");
        assertEquals(2, personalTasks.size());
    }

    @Test
    void shouldMaintainCategoryIntegrityAcrossOperations() {
        // Given - User creates tasks and performs various operations
        Task workTask = taskService.createTaskWithCategory("Important work", "Work");
        
        // When - User completes task
        taskService.completeTask(workTask.getId());
        
        // And - User updates task details
        taskService.updateTaskDetails(workTask.getId(), 
            "Completed important work", 
            Task.TaskPriority.HIGH, 
            new String[]{"completed", "work"});
        
        // And - User toggles completion
        taskService.toggleTaskCompletion(workTask.getId());
        
        // Then - Category should remain unchanged throughout operations
        Task finalTask = taskRepository.findById(workTask.getId()).orElse(null);
        assertNotNull(finalTask);
        assertEquals("Work", finalTask.getCategory());
        assertEquals("PENDING", finalTask.getStatus());
        assertEquals("Completed important work", finalTask.getDescription());
    }

    @Test
    void shouldValidateCategoryConstraintsInDatabase() {
        // Given - User tries to create task with invalid category
        String taskTitle = "Test task";
        
        // When & Then - Should reject empty category
        assertThrows(IllegalArgumentException.class, () -> {
            taskService.createTaskWithCategory(taskTitle, "");
        });
        
        // When & Then - Should reject null category
        assertThrows(IllegalArgumentException.class, () -> {
            taskService.createTaskWithCategory(taskTitle, null);
        });
        
        // When & Then - Should reject whitespace-only category
        assertThrows(IllegalArgumentException.class, () -> {
            taskService.createTaskWithCategory(taskTitle, "   ");
        });
        
        // And - No tasks should be created in database
        List<Task> allTasks = taskRepository.findAll();
        assertEquals(0, allTasks.size());
    }

    @Test
    void shouldHandleConcurrentCategoryOperations() {
        // Given - User creates multiple tasks in same category
        Task task1 = taskService.createTaskWithCategory("Concurrent task 1", "Work");
        Task task2 = taskService.createTaskWithCategory("Concurrent task 2", "Work");
        Task task3 = taskService.createTaskWithCategory("Concurrent task 3", "Personal");
        
        // When - User performs concurrent operations
        taskService.updateTaskCategory(task1.getId(), "Education");
        taskService.completeTask(task2.getId());
        taskService.updateTaskCategory(task3.getId(), "Work");
        
        // Then - Database should maintain consistency
        List<Task> workTasks = taskService.getTasksByCategory("Work");
        List<Task> educationTasks = taskService.getTasksByCategory("Education");
        List<Task> personalTasks = taskService.getTasksByCategory("Personal");
        
        assertEquals(2, workTasks.size()); // task2 (completed) and task3 (moved from Personal)
        assertEquals(1, educationTasks.size()); // task1 (moved from Work)
        assertEquals(0, personalTasks.size()); // task3 moved to Work
        
        // Verify specific task states
        Task updatedTask1 = taskRepository.findById(task1.getId()).orElse(null);
        Task updatedTask2 = taskRepository.findById(task2.getId()).orElse(null);
        Task updatedTask3 = taskRepository.findById(task3.getId()).orElse(null);
        
        assertEquals("Education", updatedTask1.getCategory());
        assertEquals("Work", updatedTask2.getCategory());
        assertEquals("COMPLETED", updatedTask2.getStatus());
        assertEquals("Work", updatedTask3.getCategory());
    }
}

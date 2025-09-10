package com.todoapp.service;

import com.todoapp.model.Task;
import com.todoapp.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@SpringBootTest
class TaskServiceTest {

    @Autowired
    private TaskService taskService;
    
    @MockBean
    private TaskRepository taskRepository;

    @BeforeEach
    void setUp() {
        // Setup is handled by Spring Boot test context
    }

    @Test
    void shouldCreateTaskWithMinimalInput() {
        // Given - User wants to create a task quickly
        String taskTitle = "Buy groceries";
        Task mockTask = new Task(taskTitle);
        mockTask.setId(1L);
        
        when(taskRepository.save(any(Task.class))).thenReturn(mockTask);
        
        // When - User creates task with just a title
        Task createdTask = taskService.createQuickTask(taskTitle);
        
        // Then - Task should be created with default settings
        assertNotNull(createdTask);
        assertEquals(taskTitle, createdTask.getTitle());
        assertNotNull(createdTask.getId());
        assertEquals(Task.TaskStatus.PENDING, createdTask.getStatusEnum());
        assertEquals(Task.TaskPriority.MEDIUM, createdTask.getPriorityEnum());
        assertNotNull(createdTask.getCreatedAt());
    }

    @Test
    void shouldNotCreateTaskWithEmptyTitle() {
        // Given - User tries to create task without title
        String emptyTitle = "";
        
        // When & Then - Should throw exception
        assertThrows(IllegalArgumentException.class, () -> {
            taskService.createQuickTask(emptyTitle);
        });
    }

    @Test
    void shouldNotCreateTaskWithNullTitle() {
        // Given - User tries to create task with null title
        String nullTitle = null;
        
        // When & Then - Should throw exception
        assertThrows(IllegalArgumentException.class, () -> {
            taskService.createQuickTask(nullTitle);
        });
    }

    @Test
    void shouldCompleteTaskWithSingleAction() {
        // Given - User has a pending task
        Task task = new Task("Complete this task");
        task.setId(1L);
        task.setStatus(Task.TaskStatus.PENDING);
        
        Task completedTask = new Task("Complete this task");
        completedTask.setId(1L);
        completedTask.setStatus(Task.TaskStatus.COMPLETED);
        
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenReturn(completedTask);
        
        // When - User marks task as complete
        Task result = taskService.completeTask(1L);
        
        // Then - Task status should be COMPLETED
        assertNotNull(result);
        assertEquals(Task.TaskStatus.COMPLETED, result.getStatusEnum());
    }

    @Test
    void shouldNotCompleteNonExistentTask() {
        // Given - User tries to complete non-existent task
        Long nonExistentId = 999L;
        
        when(taskRepository.findById(nonExistentId)).thenReturn(Optional.empty());
        
        // When & Then - Should throw exception
        assertThrows(IllegalArgumentException.class, () -> {
            taskService.completeTask(nonExistentId);
        });
    }

    @Test
    void shouldCreateTaskWithCategory() {
        // Given - User wants to create a task in specific category
        String taskTitle = "Prepare presentation";
        String category = "Work";
        
        Task mockTask = new Task(taskTitle);
        mockTask.setId(1L);
        mockTask.setCategory(category);
        
        when(taskRepository.save(any(Task.class))).thenReturn(mockTask);
        
        // When - User creates task with category
        Task createdTask = taskService.createTaskWithCategory(taskTitle, category);
        
        // Then - Task should have the specified category
        assertNotNull(createdTask);
        assertEquals(taskTitle, createdTask.getTitle());
        assertEquals(category, createdTask.getCategory());
        assertEquals(Task.TaskStatus.PENDING, createdTask.getStatusEnum());
        assertEquals(Task.TaskPriority.MEDIUM, createdTask.getPriorityEnum());
    }

    @Test
    void shouldGetTasksByCategory() {
        // Given - User has tasks in Work category
        Task workTask1 = new Task("Meeting prep");
        workTask1.setId(1L);
        workTask1.setCategory("Work");
        
        Task workTask2 = new Task("Code review");
        workTask2.setId(2L);
        workTask2.setCategory("Work");
        
        when(taskRepository.findByCategoryOrderByCreatedAtDesc("Work"))
            .thenReturn(Arrays.asList(workTask1, workTask2));
        
        // When - User filters by Work category
        List<Task> workTasks = taskService.getTasksByCategory("Work");
        
        // Then - Only work tasks should be returned
        assertEquals(2, workTasks.size());
        assertTrue(workTasks.stream().allMatch(task -> "Work".equals(task.getCategory())));
    }
}

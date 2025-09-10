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

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Transactional
class DueDatesRemindersIntegrationTest {

    @Autowired
    private TaskService taskService;

    @Autowired
    private TaskRepository taskRepository;

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();
    }

    @Test
    void shouldCreateTaskWithDueDateAndPersist() {
        // Given - User creates a task and sets due date
        Task task = taskService.createQuickTask("Task with due date");
        LocalDateTime dueDate = LocalDateTime.now().plusDays(2);
        
        // When - User sets due date
        Task updatedTask = taskService.setTaskDueDate(task.getId(), dueDate);
        
        // Then - Task should be persisted with due date
        Task persistedTask = taskRepository.findById(task.getId()).orElse(null);
        assertNotNull(persistedTask);
        assertEquals(dueDate, persistedTask.getDueDate());
        assertEquals(dueDate, updatedTask.getDueDate());
    }

    @Test
    void shouldCreateTaskWithDueDateAndReminderAndPersist() {
        // Given - User creates a task with due date
        Task task = taskService.createQuickTask("Task with reminder");
        LocalDateTime dueDate = LocalDateTime.now().plusHours(4);
        task = taskService.setTaskDueDate(task.getId(), dueDate);
        
        // When - User sets reminder
        int reminderMinutes = 60; // 1 hour before
        Task updatedTask = taskService.setTaskReminder(task.getId(), reminderMinutes);
        
        // Then - Task should be persisted with reminder
        Task persistedTask = taskRepository.findById(task.getId()).orElse(null);
        assertNotNull(persistedTask);
        assertEquals(reminderMinutes, persistedTask.getReminderMinutes());
        assertEquals(dueDate.minusMinutes(reminderMinutes), persistedTask.getReminderTime());
        assertEquals(reminderMinutes, updatedTask.getReminderMinutes());
        assertEquals(dueDate.minusMinutes(reminderMinutes), updatedTask.getReminderTime());
    }

    @Test
    void shouldUpdateDueDateAndRecalculateReminderInDatabase() {
        // Given - User has task with due date and reminder
        Task task = taskService.createQuickTask("Task to update");
        LocalDateTime originalDueDate = LocalDateTime.now().plusDays(1);
        task = taskService.setTaskDueDate(task.getId(), originalDueDate);
        task = taskService.setTaskReminder(task.getId(), 30);
        
        // When - User updates due date
        LocalDateTime newDueDate = LocalDateTime.now().plusDays(3);
        Task updatedTask = taskService.setTaskDueDate(task.getId(), newDueDate);
        
        // Then - Database should reflect updated reminder time
        Task persistedTask = taskRepository.findById(task.getId()).orElse(null);
        assertNotNull(persistedTask);
        assertEquals(newDueDate, persistedTask.getDueDate());
        assertEquals(30, persistedTask.getReminderMinutes());
        assertEquals(newDueDate.minusMinutes(30), persistedTask.getReminderTime());
    }

    @Test
    void shouldRemoveDueDateAndClearReminderInDatabase() {
        // Given - User has task with due date and reminder
        Task task = taskService.createQuickTask("Task to clear");
        LocalDateTime dueDate = LocalDateTime.now().plusDays(1);
        task = taskService.setTaskDueDate(task.getId(), dueDate);
        task = taskService.setTaskReminder(task.getId(), 45);
        
        // When - User removes due date
        Task updatedTask = taskService.removeDueDate(task.getId());
        
        // Then - Database should have cleared both due date and reminder
        Task persistedTask = taskRepository.findById(task.getId()).orElse(null);
        assertNotNull(persistedTask);
        assertNull(persistedTask.getDueDate());
        assertNull(persistedTask.getReminderMinutes());
        assertNull(persistedTask.getReminderTime());
    }

    @Test
    void shouldRetrieveTasksDueTodayFromDatabase() {
        // Given - Multiple tasks with different due dates
        LocalDateTime today = LocalDateTime.now().plusHours(2);
        LocalDateTime tomorrow = LocalDateTime.now().plusDays(1);
        LocalDateTime dayAfterTomorrow = LocalDateTime.now().plusDays(2);
        
        Task taskDueToday1 = taskService.createQuickTask("Due today 1");
        taskService.setTaskDueDate(taskDueToday1.getId(), today);
        
        Task taskDueToday2 = taskService.createQuickTask("Due today 2");
        taskService.setTaskDueDate(taskDueToday2.getId(), today.plusHours(2));
        
        Task taskDueTomorrow = taskService.createQuickTask("Due tomorrow");
        taskService.setTaskDueDate(taskDueTomorrow.getId(), tomorrow);
        
        Task taskDueDayAfterTomorrow = taskService.createQuickTask("Due day after tomorrow");
        taskService.setTaskDueDate(taskDueDayAfterTomorrow.getId(), dayAfterTomorrow);
        
        // When - Service retrieves tasks due today
        List<Task> tasksDueToday = taskService.getTasksDueToday();
        
        // Then - Only today's tasks should be returned
        assertEquals(2, tasksDueToday.size());
        assertTrue(tasksDueToday.stream().anyMatch(t -> t.getTitle().equals("Due today 1")));
        assertTrue(tasksDueToday.stream().anyMatch(t -> t.getTitle().equals("Due today 2")));
    }

    @Test
    void shouldRetrieveOverdueTasksFromDatabase() {
        // Given - Tasks with various due dates and completion status
        LocalDateTime yesterday = LocalDateTime.now().minusDays(1);
        LocalDateTime lastWeek = LocalDateTime.now().minusDays(7);
        LocalDateTime tomorrow = LocalDateTime.now().plusDays(1);
        
        Task overdueTask1 = taskService.createQuickTask("Overdue task 1");
        taskService.setTaskDueDate(overdueTask1.getId(), yesterday, true);
        
        Task overdueTask2 = taskService.createQuickTask("Overdue task 2");
        taskService.setTaskDueDate(overdueTask2.getId(), lastWeek, true);
        
        Task completedOverdueTask = taskService.createQuickTask("Completed overdue");
        taskService.setTaskDueDate(completedOverdueTask.getId(), yesterday, true);
        taskService.completeTask(completedOverdueTask.getId());
        
        Task futureTask = taskService.createQuickTask("Future task");
        taskService.setTaskDueDate(futureTask.getId(), tomorrow);
        
        // When - Service retrieves overdue tasks
        List<Task> overdueTasks = taskService.getOverdueTasks();
        
        // Then - Only incomplete overdue tasks should be returned
        assertEquals(2, overdueTasks.size());
        assertTrue(overdueTasks.stream().anyMatch(t -> t.getTitle().equals("Overdue task 1")));
        assertTrue(overdueTasks.stream().anyMatch(t -> t.getTitle().equals("Overdue task 2")));
        assertFalse(overdueTasks.stream().anyMatch(t -> t.getTitle().equals("Completed overdue")));
        assertFalse(overdueTasks.stream().anyMatch(t -> t.getTitle().equals("Future task")));
    }

    @Test
    void shouldRetrieveTasksWithUpcomingRemindersFromDatabase() {
        // Given - Tasks with reminders at different times
        LocalDateTime soonDueDate = LocalDateTime.now().plusMinutes(45);
        LocalDateTime laterDueDate = LocalDateTime.now().plusHours(3);
        LocalDateTime muchLaterDueDate = LocalDateTime.now().plusDays(1);
        
        Task soonReminderTask = taskService.createQuickTask("Reminder soon");
        taskService.setTaskDueDate(soonReminderTask.getId(), soonDueDate);
        taskService.setTaskReminder(soonReminderTask.getId(), 30); // Reminder in 15 minutes
        
        Task laterReminderTask = taskService.createQuickTask("Reminder later");
        taskService.setTaskDueDate(laterReminderTask.getId(), laterDueDate);
        taskService.setTaskReminder(laterReminderTask.getId(), 15); // Reminder in ~3 hours
        
        Task muchLaterReminderTask = taskService.createQuickTask("Reminder much later");
        taskService.setTaskDueDate(muchLaterReminderTask.getId(), muchLaterDueDate);
        taskService.setTaskReminder(muchLaterReminderTask.getId(), 60); // Reminder in ~23 hours
        
        Task completedTaskWithReminder = taskService.createQuickTask("Completed with reminder");
        taskService.setTaskDueDate(completedTaskWithReminder.getId(), soonDueDate);
        taskService.setTaskReminder(completedTaskWithReminder.getId(), 30);
        taskService.completeTask(completedTaskWithReminder.getId());
        
        // When - Service retrieves tasks with upcoming reminders (next 60 minutes)
        List<Task> upcomingReminders = taskService.getTasksWithUpcomingReminders(60);
        
        // Then - Only incomplete tasks with reminders in next hour should be returned
        assertEquals(1, upcomingReminders.size());
        assertEquals("Reminder soon", upcomingReminders.get(0).getTitle());
    }

    @Test
    void shouldHandleMultipleOperationsInSequence() {
        // Given - User creates task and performs multiple operations
        Task task = taskService.createQuickTask("Complex task workflow");
        
        // When - User sets due date
        LocalDateTime dueDate = LocalDateTime.now().plusDays(2);
        task = taskService.setTaskDueDate(task.getId(), dueDate);
        
        // And - User adds reminder
        task = taskService.setTaskReminder(task.getId(), 120); // 2 hours before
        
        // And - User updates task details
        task = taskService.updateTaskDetails(task.getId(), 
            "This is a complex task with multiple updates", 
            Task.TaskPriority.HIGH, 
            new String[]{"important", "deadline"});
        
        // And - User updates due date again
        LocalDateTime newDueDate = LocalDateTime.now().plusDays(5);
        task = taskService.setTaskDueDate(task.getId(), newDueDate);
        
        // Then - All changes should be persisted correctly
        Task finalTask = taskRepository.findById(task.getId()).orElse(null);
        assertNotNull(finalTask);
        assertEquals("Complex task workflow", finalTask.getTitle());
        assertEquals("This is a complex task with multiple updates", finalTask.getDescription());
        assertEquals("HIGH", finalTask.getPriority());
        assertEquals(2, finalTask.getTags().size());
        assertTrue(finalTask.getTags().contains("important"));
        assertTrue(finalTask.getTags().contains("deadline"));
        assertEquals(newDueDate, finalTask.getDueDate());
        assertEquals(120, finalTask.getReminderMinutes());
        assertEquals(newDueDate.minusMinutes(120), finalTask.getReminderTime());
    }

    @Test
    void shouldValidatePastDueDateRejection() {
        // Given - User has a task
        Task task = taskService.createQuickTask("Task with invalid date");
        LocalDateTime pastDate = LocalDateTime.now().minusHours(1);
        
        // When & Then - Should reject past due date
        assertThrows(IllegalArgumentException.class, () -> {
            taskService.setTaskDueDate(task.getId(), pastDate);
        });
        
        // And - Task should remain unchanged in database
        Task unchangedTask = taskRepository.findById(task.getId()).orElse(null);
        assertNotNull(unchangedTask);
        assertNull(unchangedTask.getDueDate());
    }

    @Test
    void shouldValidateReminderWithoutDueDateRejection() {
        // Given - User has a task without due date
        Task task = taskService.createQuickTask("Task without due date");
        
        // When & Then - Should reject reminder without due date
        assertThrows(IllegalStateException.class, () -> {
            taskService.setTaskReminder(task.getId(), 60);
        });
        
        // And - Task should remain unchanged in database
        Task unchangedTask = taskRepository.findById(task.getId()).orElse(null);
        assertNotNull(unchangedTask);
        assertNull(unchangedTask.getReminderMinutes());
        assertNull(unchangedTask.getReminderTime());
    }
}

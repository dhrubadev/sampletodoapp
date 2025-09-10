package com.todoapp.service;

import com.todoapp.model.Task;
import com.todoapp.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class TaskService {

    @Autowired
    private TaskRepository taskRepository;

    public Task createQuickTask(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Task title cannot be null or empty");
        }
        
        Task task = new Task(title.trim());
        return taskRepository.save(task);
    }
    
    public List<Task> getAllTasks() {
        return taskRepository.findAllByOrderByCreatedAtDesc();
    }
    
    public List<Task> getTasksByStatus(Task.TaskStatus status) {
        return taskRepository.findByStatusOrderByCreatedAtDesc(status);
    }

    public Task completeTask(Long taskId) {
        Optional<Task> taskOptional = taskRepository.findById(taskId);
        
        if (taskOptional.isEmpty()) {
            throw new IllegalArgumentException("Task not found with id: " + taskId);
        }
        
        Task task = taskOptional.get();
        
        if (task.getStatus().equals("COMPLETED")) {
            throw new IllegalStateException("Task is already completed");
        }
        
        task.setStatus(Task.TaskStatus.COMPLETED);
        return taskRepository.save(task);
    }

    public Task toggleTaskCompletion(Long taskId) {
        Optional<Task> taskOptional = taskRepository.findById(taskId);
        
        if (taskOptional.isEmpty()) {
            throw new IllegalArgumentException("Task not found with id: " + taskId);
        }
        
        Task task = taskOptional.get();
        
        if (task.getStatus().equals("COMPLETED")) {
            task.setStatus(Task.TaskStatus.PENDING);
        } else {
            task.setStatus(Task.TaskStatus.COMPLETED);
        }
        
        return taskRepository.save(task);
    }

    // NEW METHODS FOR TASK DETAILS USER STORY

    public Task updateTaskDescription(Long taskId, String description) {
        Optional<Task> taskOptional = taskRepository.findById(taskId);
        
        if (taskOptional.isEmpty()) {
            throw new IllegalArgumentException("Task not found with id: " + taskId);
        }
        
        Task task = taskOptional.get();
        task.setDescription(description);
        return taskRepository.save(task);
    }

    public Task updateTaskPriority(Long taskId, Task.TaskPriority priority) {
        Optional<Task> taskOptional = taskRepository.findById(taskId);
        
        if (taskOptional.isEmpty()) {
            throw new IllegalArgumentException("Task not found with id: " + taskId);
        }
        
        Task task = taskOptional.get();
        task.setPriority(priority);
        return taskRepository.save(task);
    }

    public Task addTagsToTask(Long taskId, String[] tags) {
        Optional<Task> taskOptional = taskRepository.findById(taskId);
        
        if (taskOptional.isEmpty()) {
            throw new IllegalArgumentException("Task not found with id: " + taskId);
        }
        
        Task task = taskOptional.get();
        
        if (tags != null) {
            for (String tag : tags) {
                task.addTag(tag);
            }
        }
        
        return taskRepository.save(task);
    }

    public Task removeTagsFromTask(Long taskId, String[] tags) {
        Optional<Task> taskOptional = taskRepository.findById(taskId);
        
        if (taskOptional.isEmpty()) {
            throw new IllegalArgumentException("Task not found with id: " + taskId);
        }
        
        Task task = taskOptional.get();
        
        if (tags != null) {
            for (String tag : tags) {
                task.removeTag(tag);
            }
        }
        
        return taskRepository.save(task);
    }

    public Task updateTaskDetails(Long taskId, String description, Task.TaskPriority priority, String[] tags) {
        Optional<Task> taskOptional = taskRepository.findById(taskId);
        
        if (taskOptional.isEmpty()) {
            throw new IllegalArgumentException("Task not found with id: " + taskId);
        }
        
        Task task = taskOptional.get();
        
        // Update description
        task.setDescription(description);
        
        // Update priority
        if (priority != null) {
            task.setPriority(priority);
        }
        
        // Update tags
        if (tags != null) {
            Set<String> newTags = new HashSet<>();
            for (String tag : tags) {
                if (tag != null && !tag.trim().isEmpty()) {
                    newTags.add(tag.trim().toLowerCase());
                }
            }
            task.setTags(newTags);
        }
        
        return taskRepository.save(task);
    }

    // NEW METHODS FOR DUE DATES & REMINDERS USER STORY
    
    public Task setTaskDueDate(Long taskId, LocalDateTime dueDate) {
        return setTaskDueDate(taskId, dueDate, false);
    }
    
    public Task setTaskDueDate(Long taskId, LocalDateTime dueDate, boolean allowPastDates) {
        if (!allowPastDates && dueDate != null && dueDate.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Due date cannot be in the past");
        }
        
        Task task = taskRepository.findById(taskId)
            .orElseThrow(() -> new IllegalArgumentException("Task not found: " + taskId));
        
        task.setDueDate(dueDate);
        return taskRepository.save(task);
    }
    
    public Task setTaskReminder(Long taskId, Integer reminderMinutes) {
        Task task = taskRepository.findById(taskId)
            .orElseThrow(() -> new IllegalArgumentException("Task not found: " + taskId));
        
        if (task.getDueDate() == null) {
            throw new IllegalStateException("Cannot set reminder for task without due date");
        }
        
        task.setReminderMinutes(reminderMinutes);
        return taskRepository.save(task);
    }
    
    public Task removeDueDate(Long taskId) {
        Task task = taskRepository.findById(taskId)
            .orElseThrow(() -> new IllegalArgumentException("Task not found: " + taskId));
        
        task.setDueDate(null); // This will also clear reminder via model logic
        return taskRepository.save(task);
    }
    
    public List<Task> getTasksDueToday() {
        LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime endOfDay = startOfDay.plusDays(1).minusNanos(1);
        return taskRepository.findTasksDueBetween(startOfDay, endOfDay);
    }
    
    public List<Task> getOverdueTasks() {
        LocalDateTime now = LocalDateTime.now();
        return taskRepository.findOverdueTasks(now);
    }
    
    public List<Task> getTasksWithUpcomingReminders(int withinMinutes) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime future = now.plusMinutes(withinMinutes);
        return taskRepository.findTasksWithRemindersBetween(now, future);
    }

    // NEW METHODS FOR WORK/PERSONAL SEPARATION USER STORY
    
    public Task createTaskWithCategory(String title, String category) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Task title cannot be null or empty");
        }
        
        Task task = new Task(title, category);
        return taskRepository.save(task);
    }
    
    public Task updateTaskCategory(Long taskId, String category) {
        Task task = taskRepository.findById(taskId)
            .orElseThrow(() -> new IllegalArgumentException("Task not found: " + taskId));
        
        task.setCategory(category);
        return taskRepository.save(task);
    }
    
    public List<Task> getTasksByCategory(String category) {
        return taskRepository.findByCategoryOrderByCreatedAtDesc(category);
    }
    
    public List<String> getAllCategories() {
        return taskRepository.findDistinctCategories();
    }
    
    public Map<String, Long> getTaskCountByCategory() {
        List<Object[]> results = taskRepository.countTasksByCategory();
        return results.stream()
            .collect(Collectors.toMap(
                result -> (String) result[0],
                result -> (Long) result[1]
            ));
    }
    
    public Map<String, Long> getPendingTaskCountByCategory() {
        List<Object[]> results = taskRepository.countPendingTasksByCategory();
        return results.stream()
            .collect(Collectors.toMap(
                result -> (String) result[0],
                result -> (Long) result[1]
            ));
    }
    
    public Task updateTaskDetailsWithCategory(Long taskId, String description, 
                                            Task.TaskPriority priority, String[] tags, String category) {
        Task task = taskRepository.findById(taskId)
            .orElseThrow(() -> new IllegalArgumentException("Task not found: " + taskId));
        
        // Update description
        if (description != null) {
            task.setDescription(description);
        }
        
        // Update priority
        if (priority != null) {
            task.setPriority(priority);
        }
        
        // Update category
        if (category != null) {
            task.setCategory(category);
        }
        
        // Update tags
        if (tags != null) {
            Set<String> normalizedTags = new HashSet<>();
            for (String tag : tags) {
                if (tag != null && !tag.trim().isEmpty()) {
                    normalizedTags.add(tag.trim().toLowerCase());
                }
            }
            task.setTags(normalizedTags);
        }
        
        return taskRepository.save(task);
    }
}

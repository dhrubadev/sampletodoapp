package com.todoapp.repository;

import com.todoapp.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    
    List<Task> findByStatusOrderByCreatedAtDesc(Task.TaskStatus status);
    
    List<Task> findAllByOrderByCreatedAtDesc();
    
    // NEW QUERY METHODS FOR DUE DATES & REMINDERS
    
    @Query("SELECT t FROM Task t WHERE t.dueDate BETWEEN :startDate AND :endDate ORDER BY t.dueDate ASC")
    List<Task> findTasksDueBetween(@Param("startDate") LocalDateTime startDate, 
                                   @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT t FROM Task t WHERE t.dueDate < :currentTime AND t.status != 'COMPLETED' ORDER BY t.dueDate ASC")
    List<Task> findOverdueTasks(@Param("currentTime") LocalDateTime currentTime);
    
    @Query("SELECT t FROM Task t WHERE t.reminderTime BETWEEN :startTime AND :endTime AND t.status != 'COMPLETED' ORDER BY t.reminderTime ASC")
    List<Task> findTasksWithRemindersBetween(@Param("startTime") LocalDateTime startTime, 
                                             @Param("endTime") LocalDateTime endTime);
    
    // NEW QUERY METHODS FOR WORK/PERSONAL SEPARATION
    
    List<Task> findByCategoryOrderByCreatedAtDesc(String category);
    
    @Query("SELECT DISTINCT t.category FROM Task t ORDER BY t.category")
    List<String> findDistinctCategories();
    
    @Query("SELECT t.category, COUNT(t) FROM Task t GROUP BY t.category")
    List<Object[]> countTasksByCategory();
    
    @Query("SELECT t.category, COUNT(t) FROM Task t WHERE t.status = 'PENDING' GROUP BY t.category")
    List<Object[]> countPendingTasksByCategory();
    
    @Query("SELECT t FROM Task t WHERE t.dueDate BETWEEN :start AND :end")
    List<Task> findTasksWithDueDateBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    
    @Query("SELECT t FROM Task t WHERE t.reminderTime <= :now AND t.status = 'PENDING'")
    List<Task> findTasksWithRemindersBeforeOrAt(@Param("now") LocalDateTime now);
    
    List<Task> findByCategory(String category);
}

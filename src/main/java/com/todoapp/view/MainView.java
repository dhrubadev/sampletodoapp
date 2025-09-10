package com.todoapp.view;

import com.todoapp.model.Task;
import com.todoapp.service.TaskService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

@Route("")
public class MainView extends VerticalLayout {

    private final TaskService taskService;
    private final Grid<Task> taskGrid;
    private final TextField taskInput;
    private final ComboBox<String> categoryFilter;
    private final ComboBox<String> quickCategorySelect;

    @Autowired
    public MainView(TaskService taskService) {
        this.taskService = taskService;
        
        // Create header
        H1 title = new H1("📝 Todo App");
        
        // Create category filter
        categoryFilter = new ComboBox<>("Filter by Category");
        categoryFilter.setPlaceholder("All Categories");
        categoryFilter.setClearButtonVisible(true);
        categoryFilter.addValueChangeListener(e -> refreshGrid());
        updateCategoryFilterOptions();
        
        // Create task input with category selection
        taskInput = new TextField();
        taskInput.setPlaceholder("Enter a new task...");
        taskInput.setWidth("300px");
        
        quickCategorySelect = new ComboBox<>("Category");
        quickCategorySelect.setItems("Personal", "Work", "Education", "Health", "Shopping");
        quickCategorySelect.setValue("Personal");
        quickCategorySelect.setWidth("150px");
        
        Button addButton = new Button("Add Task ➕", e -> addTask());
        
        // Allow Enter key to add task
        taskInput.addKeyPressListener(com.vaadin.flow.component.Key.ENTER, e -> addTask());
        
        HorizontalLayout inputLayout = new HorizontalLayout(taskInput, quickCategorySelect, addButton);
        inputLayout.setAlignItems(Alignment.END);
        
        HorizontalLayout filterLayout = new HorizontalLayout(categoryFilter);
        filterLayout.setAlignItems(Alignment.CENTER);
        
        // Create task grid
        taskGrid = new Grid<>(Task.class, false);
        setupTaskGrid();
        
        // Layout
        add(title, filterLayout, inputLayout, taskGrid);
        setSizeFull();
        
        // Load initial data
        refreshGrid();
    }

    private void setupTaskGrid() {
        // Checkbox column for completion
        taskGrid.addComponentColumn(task -> {
            Checkbox checkbox = new Checkbox(Task.TaskStatus.COMPLETED.equals(task.getStatusEnum()));
            checkbox.addValueChangeListener(e -> toggleTaskCompletion(task));
            return checkbox;
        }).setHeader("✓").setWidth("60px").setFlexGrow(0);

        // Task title column with styling
        taskGrid.addComponentColumn(task -> {
            Span titleSpan = new Span(task.getTitle());
            if (Task.TaskStatus.COMPLETED.equals(task.getStatusEnum())) {
                titleSpan.getStyle().set("text-decoration", "line-through");
                titleSpan.getStyle().set("color", "var(--lumo-disabled-text-color)");
            }
            return titleSpan;
        }).setHeader("Task").setFlexGrow(1);

        // Category column with color coding
        taskGrid.addComponentColumn(task -> {
            Span categorySpan = new Span(task.getCategory());
            // Add visual styling based on category
            switch (task.getCategory()) {
                case "Work":
                    categorySpan.getElement().getThemeList().add("badge contrast");
                    break;
                case "Personal":
                    categorySpan.getElement().getThemeList().add("badge success");
                    break;
                case "Education":
                    categorySpan.getElement().getThemeList().add("badge primary");
                    break;
                case "Health":
                    categorySpan.getElement().getThemeList().add("badge error");
                    break;
                default:
                    categorySpan.getElement().getThemeList().add("badge");
                    break;
            }
            return categorySpan;
        }).setHeader("Category").setWidth("120px");

        // Priority column
        taskGrid.addColumn(Task::getPriority).setHeader("Priority").setWidth("100px");

        // Tags column
        taskGrid.addColumn(task -> 
            task.getTags() == null || task.getTags().isEmpty() ? "" : String.join(", ", task.getTags())
        ).setHeader("Tags").setWidth("150px");

        // Due date column
        taskGrid.addColumn(task -> {
            if (task.getDueDate() != null) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");
                return task.getDueDate().format(formatter);
            }
            return "";
        }).setHeader("Due Date").setWidth("150px");

        // Reminder column
        taskGrid.addColumn(task -> {
            if (task.getReminderMinutes() != null) {
                int minutes = task.getReminderMinutes();
                if (minutes >= 60) {
                    return (minutes / 60) + "h " + (minutes % 60) + "m before";
                } else {
                    return minutes + "m before";
                }
            }
            return "";
        }).setHeader("Reminder").setWidth("120px");

        // Status column
        taskGrid.addColumn(Task::getStatus).setHeader("Status").setWidth("100px");

        // Double-click to edit
        taskGrid.addItemDoubleClickListener(e -> openTaskDetailsDialog(e.getItem()));
        
        taskGrid.setHeight("400px");
    }

    private void addTask() {
        String title = taskInput.getValue().trim();
        String category = quickCategorySelect.getValue();
        
        if (!title.isEmpty()) {
            try {
                if (category != null && !category.isEmpty()) {
                    taskService.createTaskWithCategory(title, category);
                } else {
                    taskService.createQuickTask(title);
                }
                taskInput.clear();
                refreshGrid();
                updateCategoryFilterOptions();
                Notification.show("✅ Task added: " + title, 3000, Notification.Position.TOP_CENTER);
            } catch (Exception e) {
                Notification.show("❌ Error: " + e.getMessage(), 3000, Notification.Position.TOP_CENTER);
            }
        }
    }

    private void toggleTaskCompletion(Task task) {
        try {
            taskService.toggleTaskCompletion(task.getId());
            refreshGrid();
            String message = Task.TaskStatus.COMPLETED.equals(task.getStatusEnum()) ? 
                "📋 Task marked as pending: " + task.getTitle() :
                "🎉 Task completed: " + task.getTitle();
            Notification.show(message, 3000, Notification.Position.TOP_CENTER);
        } catch (Exception e) {
            Notification.show("❌ Error: " + e.getMessage(), 3000, Notification.Position.TOP_CENTER);
            refreshGrid(); // Refresh to revert checkbox state
        }
    }

    private void openTaskDetailsDialog(Task task) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("📋 Task Details");
        dialog.setWidth("500px");
        dialog.setHeight("650px");

        // Form fields
        TextField titleField = new TextField("Title");
        titleField.setValue(task.getTitle() != null ? task.getTitle() : "");
        titleField.setWidthFull();

        TextArea descriptionArea = new TextArea("Description");
        descriptionArea.setValue(task.getDescription() != null ? task.getDescription() : "");
        descriptionArea.setWidthFull();
        descriptionArea.setHeight("100px");

        ComboBox<Task.TaskPriority> priorityCombo = new ComboBox<>("Priority");
        priorityCombo.setItems(Task.TaskPriority.values());
        priorityCombo.setValue(task.getPriorityEnum());
        priorityCombo.setWidthFull();

        ComboBox<String> categoryCombo = new ComboBox<>("Category");
        List<String> allCategories = taskService.getAllCategories();
        allCategories.addAll(Arrays.asList("Personal", "Work", "Education", "Health", "Shopping"));
        categoryCombo.setItems(allCategories.stream().distinct().toList());
        categoryCombo.setValue(task.getCategory());
        categoryCombo.setAllowCustomValue(true);
        categoryCombo.addCustomValueSetListener(e -> categoryCombo.setValue(e.getDetail()));
        categoryCombo.setWidthFull();

        TextField tagsField = new TextField("Tags (comma-separated)");
        tagsField.setValue(task.getTags().isEmpty() ? "" : String.join(", ", task.getTags()));
        tagsField.setWidthFull();

        // Due date picker
        DateTimePicker dueDatePicker = new DateTimePicker("Due Date");
        dueDatePicker.setValue(task.getDueDate());
        dueDatePicker.setWidthFull();

        // Reminder configuration
        IntegerField reminderField = new IntegerField("Reminder (minutes before due date)");
        reminderField.setValue(task.getReminderMinutes());
        reminderField.setMin(1);
        reminderField.setMax(10080); // Max 1 week
        reminderField.setWidthFull();
        reminderField.setHelperText("Leave empty for no reminder");

        // Enable/disable reminder based on due date
        dueDatePicker.addValueChangeListener(e -> {
            reminderField.setEnabled(e.getValue() != null);
            if (e.getValue() == null) {
                reminderField.setValue(null);
            }
        });
        reminderField.setEnabled(task.getDueDate() != null);

        VerticalLayout formLayout = new VerticalLayout(
            titleField, descriptionArea, priorityCombo, categoryCombo, tagsField, dueDatePicker, reminderField
        );
        formLayout.setPadding(false);
        formLayout.setSpacing(true);

        dialog.add(formLayout);

        // Buttons
        Button saveButton = new Button("💾 Save", e -> {
            try {
                // Validate due date
                LocalDateTime dueDate = dueDatePicker.getValue();
                if (dueDate != null && dueDate.isBefore(LocalDateTime.now())) {
                    Notification.show("❌ Due date cannot be in the past", 3000, Notification.Position.TOP_CENTER);
                    return;
                }

                // Update task details
                String description = descriptionArea.getValue().trim();
                Task.TaskPriority priority = priorityCombo.getValue();
                String category = categoryCombo.getValue();
                String tagsText = tagsField.getValue().trim();
                String[] tags = tagsText.isEmpty() ? new String[0] : 
                    Arrays.stream(tagsText.split(","))
                          .map(String::trim)
                          .filter(tag -> !tag.isEmpty())
                          .toArray(String[]::new);

                // Update all details including category
                taskService.updateTaskDetailsWithCategory(task.getId(), 
                    description.isEmpty() ? null : description, priority, tags, category);

                // Update due date
                taskService.setTaskDueDate(task.getId(), dueDate);

                // Update reminder if due date is set
                if (dueDate != null && reminderField.getValue() != null) {
                    taskService.setTaskReminder(task.getId(), reminderField.getValue());
                }

                refreshGrid();
                updateCategoryFilterOptions();
                dialog.close();
                Notification.show("✅ Task updated successfully", 3000, Notification.Position.TOP_CENTER);
            } catch (Exception ex) {
                Notification.show("❌ Error: " + ex.getMessage(), 3000, Notification.Position.TOP_CENTER);
            }
        });

        Button cancelButton = new Button("❌ Cancel", e -> dialog.close());

        HorizontalLayout buttonLayout = new HorizontalLayout(saveButton, cancelButton);
        buttonLayout.setJustifyContentMode(JustifyContentMode.END);
        buttonLayout.setWidthFull();

        dialog.getFooter().add(buttonLayout);
        dialog.open();
    }

    private void updateCategoryFilterOptions() {
        List<String> categories = taskService.getAllCategories();
        categoryFilter.setItems(categories);
    }

    private void refreshGrid() {
        String selectedCategory = categoryFilter.getValue();
        if (selectedCategory != null && !selectedCategory.isEmpty()) {
            taskGrid.setItems(taskService.getTasksByCategory(selectedCategory));
        } else {
            taskGrid.setItems(taskService.getAllTasks());
        }
    }
}

package com.taskplanner;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class Task implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String id = UUID.randomUUID().toString();
    private String title, description;
    private TaskCategory category;
    private Priority priority;
    private TaskStatus status = TaskStatus.TO_DO;
    private LocalDate dueDate;
    private LocalDateTime reminderAt;

    public Task(String title, String description, TaskCategory category, Priority priority,
                LocalDate dueDate, LocalDateTime reminderAt) {
        setTitle(title);
        this.description = description == null ? "" : description.trim();
        this.category = category == null ? TaskCategory.OTHER : category;
        this.priority = priority == null ? Priority.MEDIUM : priority;
        this.dueDate = dueDate;
        this.reminderAt = reminderAt;
    }
    public String getId(){return id;} public String getTitle(){return title;}
    public String getDescription(){return description;} public TaskCategory getCategory(){return category;}
    public Priority getPriority(){return priority;} public TaskStatus getStatus(){return status;}
    public LocalDate getDueDate(){return dueDate;} public LocalDateTime getReminderAt(){return reminderAt;}
    public void setTitle(String v){if(v==null||v.isBlank())throw new IllegalArgumentException("Enter a task title."); title=v.trim();}
    public void setStatus(TaskStatus v){status=v==null?TaskStatus.TO_DO:v;}
    @Override public String toString(){return title;}
}

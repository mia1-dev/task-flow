package model;

import exception.InvalidTaskException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class Task implements Comparable<Task> {
    private String title;
    private int priority;
    private LocalDate deadline;
    private boolean isCompleted;
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    public Task(String title, int priority, String deadline) throws InvalidTaskException {
        setTitle(title);
        setPriority(priority);
        setDeadline(deadline);
        this.isCompleted = false;
    }
    
    public Task(String title, int priority, LocalDate deadline, boolean isCompleted) {
        this.title = title;
        this.priority = priority;
        this.deadline = deadline;
        this.isCompleted = isCompleted;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) throws InvalidTaskException {
        if (title == null || title.trim().isEmpty()) {
            throw new InvalidTaskException("عنوان وظیفه نمی‌تواند خالی باشد");
        }
        this.title = title.trim();
    }
    
    public int getPriority() {
        return priority;
    }
    
    public void setPriority(int priority) throws InvalidTaskException {
        if (priority < 1 || priority > 5) {
            throw new InvalidTaskException("اولویت باید بین 1 تا 5 باشد");
        }
        this.priority = priority;
    }
    
    public LocalDate getDeadline() {
        return deadline;
    }
    
    public void setDeadline(String deadline) throws InvalidTaskException {
        try {
            this.deadline = LocalDate.parse(deadline, DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new InvalidTaskException("فرمت تاریخ باید yyyy-MM-dd باشد");
        }
    }
    
    public boolean isCompleted() {
        return isCompleted;
    }
    
    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }
    
    public String toFileString() {
        return String.format("%s|%d|%s|%b", 
            title, 
            priority, 
            deadline.format(DATE_FORMATTER), 
            isCompleted
        );
    }
    
    public static Task fromFileString(String line) throws InvalidTaskException {
        String[] parts = line.split("\\|");
        if (parts.length != 4) {
            throw new InvalidTaskException("فرمت داده در فایل نامعتبر است");
        }
        
        String title = parts[0];
        int priority = Integer.parseInt(parts[1]);
        LocalDate deadline = LocalDate.parse(parts[2], DATE_FORMATTER);
        boolean isCompleted = Boolean.parseBoolean(parts[3]);
        
        return new Task(title, priority, deadline, isCompleted);
    }
    
    @Override
    public int compareTo(Task other) {
        return Integer.compare(other.priority, this.priority);
    }
    
    @Override
    public String toString() {
        return String.format(" %s | اولویت: %d | مهلت: %s | وضعیت: %s",
            title, 
            priority, 
            deadline.format(DATE_FORMATTER), 
            isCompleted ? " انجام شده" : " انجام نشده"
        );
    }
}
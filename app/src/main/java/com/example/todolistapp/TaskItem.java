package com.example.todolistapp;

public class TaskItem {
    private String title;
    private String priority; // "High", "Medium", "Low"
    private String category; // "Study", "Work", "Personal", "Health"
    private String dueDate;  // e.g., "28/12/2026" or "No date"
    private boolean isDone;

    public TaskItem(String title, String priority, String category, String dueDate, boolean isDone) {
        this.title = title;
        this.priority = priority;
        this.category = category;
        this.dueDate = dueDate;
        this.isDone = isDone;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }

    public boolean isDone() { return isDone; }
    public void setDone(boolean done) { isDone = done; }
}

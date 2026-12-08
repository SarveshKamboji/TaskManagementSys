package com.example.Task_Management_System.model;

public class Task {
    private Long taskId;
    private String title;
    private String description;
    private TaskStatus status;
    private Long userId;

    public Task(){

    }

    public Task(Long taskId,String title,String description,TaskStatus status,Long userId) {
        this.taskId=taskId;
        this.title=title;
        this.description=description;
        this.status=status;
        this.userId=userId;
    }
    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId=taskId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title=title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description=description;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status=status;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId=userId;
    }

}

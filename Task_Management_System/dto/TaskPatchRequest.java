package com.example.Task_Management_System.dto;

import com.example.Task_Management_System.model.TaskStatus;
import jakarta.validation.constraints.Size;

public class TaskPatchRequest {
    @Size(max=150,message="Title cannot exceed 150 characters")
    private String title;

    private String description;

    private TaskStatus status;

    private Long userId;

    public TaskPatchRequest() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}


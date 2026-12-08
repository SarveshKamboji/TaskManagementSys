package com.example.Task_Management_System.dto;

import com.example.Task_Management_System.model.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class TaskRequest {
    @NotBlank(message="Title cannot be empty")
    @Size(max=150,message="Title cannot exceed 150 characters")
    private String title;

    @NotBlank(message="Description cannot be empty")
    private String description;

    @NotNull(message="Status is required")
    private TaskStatus status;

    @NotNull(message="User Id required")
    private Long userId;

    public TaskRequest() {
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

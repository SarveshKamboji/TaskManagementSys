package com.example.Task_Management_System.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public class UserPatchRequest {
    @Size(max=100,message="Name cannot exceed 100 characters")
    private String name;

    @Email(message="Enter a valid email address")
    private String email;

    public UserPatchRequest() {

    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}

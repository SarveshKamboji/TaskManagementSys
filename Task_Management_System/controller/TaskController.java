
package com.example.Task_Management_System.controller;

import com.example.Task_Management_System.dto.TaskRequest;
import com.example.Task_Management_System.dto.TaskPatchRequest;
import com.example.Task_Management_System.model.Task;
import com.example.Task_Management_System.model.TaskStatus;
import com.example.Task_Management_System.services.TaskService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    // Constructor Injection
    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // 1. CREATE TASK
    @PostMapping
    public ResponseEntity<Task> createTask(
            @Valid @RequestBody TaskRequest request) {

        Task task = taskService.createTask(request);

        return new ResponseEntity<>(task, HttpStatus.CREATED);
    }

    // 2. GET ALL TASKS
    @GetMapping
    public ResponseEntity<List<Task>> getAllTasks() {

        return ResponseEntity.ok(taskService.getAllTasks());
    }

    // 3. GET TASK BY ID
    @GetMapping("/{id}")
    public ResponseEntity<Task> getTaskById(
            @PathVariable Long id) {

        return ResponseEntity.ok(taskService.getTaskById(id));
    }

    // 4. UPDATE TASK - PUT
    @PutMapping("/{id}")
    public ResponseEntity<Task> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequest request) {

        return ResponseEntity.ok(
                taskService.updateTask(id, request));
    }

    // 5. PARTIAL UPDATE - PATCH
    @PatchMapping("/{id}")
    public ResponseEntity<Task> patchTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskPatchRequest request) {

        return ResponseEntity.ok(
                taskService.patchTask(id, request));
    }

    // 6. DELETE TASK
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteTask(@PathVariable Long id) {

        taskService.deleteTask(id);

        return ResponseEntity.ok("Task deleted successfully!");
    }

    // 7. GET TASKS BY STATUS
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Task>> getTasksByStatus(
            @PathVariable TaskStatus status) {

        return ResponseEntity.ok(
                taskService.getTasksByStatus(status));
    }

    // 8. GET TASKS BY USER ID
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Task>> getTasksByUserId(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                taskService.getTasksByUserId(userId));
    }
}

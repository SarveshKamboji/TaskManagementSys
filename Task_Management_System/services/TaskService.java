
package com.example.Task_Management_System.services;

import com.example.Task_Management_System.dto.TaskRequest;
import com.example.Task_Management_System.dto.TaskPatchRequest;
import com.example.Task_Management_System.exception.ResourceNotFoundException;
import com.example.Task_Management_System.model.Task;
import com.example.Task_Management_System.model.TaskStatus;
import com.example.Task_Management_System.repository.TaskRepository;
import com.example.Task_Management_System.repository.UserRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    // Constructor Injection
    public TaskService(TaskRepository taskRepository,
                       UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    // 1. CREATE TASK
    public Task createTask(TaskRequest request) {

        if (!userRepository.existsById(request.getUserId())) {
            throw new ResourceNotFoundException(
                    "User not found with ID: " + request.getUserId());
        }

        Task task = new Task(
                null,
                request.getTitle(),
                request.getDescription(),
                request.getStatus(),
                request.getUserId()
        );

        return taskRepository.save(task);
    }

    // 2. GET ALL TASKS
    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    // 3. GET TASK BY ID
    public Task getTaskById(Long id) {
        Task task = taskRepository.findById(id);

        if (task == null) {
            throw new ResourceNotFoundException(
                    "Task not found with ID: " + id);
        }

        return task;
    }

    // 4. UPDATE TASK - PUT
    public Task updateTask(Long id, TaskRequest request) {

        Task task = getTaskById(id);

        if (!userRepository.existsById(request.getUserId())) {
            throw new ResourceNotFoundException(
                    "User not found with ID: " + request.getUserId());
        }

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStatus(request.getStatus());
        task.setUserId(request.getUserId());

        return taskRepository.save(task);
    }

    // 5. PARTIAL UPDATE - PATCH
    public Task patchTask(Long id, TaskPatchRequest request) {

        Task task = getTaskById(id);

        if (request.getTitle() != null) {
            if (request.getTitle().isBlank()) {
                throw new IllegalArgumentException(
                        "Task title cannot be blank");
            }
            task.setTitle(request.getTitle());
        }

        if (request.getDescription() != null) {
            if (request.getDescription().isBlank()) {
                throw new IllegalArgumentException(
                        "Task description cannot be blank");
            }
            task.setDescription(request.getDescription());
        }

        if (request.getStatus() != null) {
            task.setStatus(request.getStatus());
        }

        if (request.getUserId() != null) {

            if (!userRepository.existsById(request.getUserId())) {
                throw new ResourceNotFoundException(
                        "User not found with ID: " + request.getUserId());
            }

            task.setUserId(request.getUserId());
        }

        return taskRepository.save(task);
    }

    // 6. DELETE TASK
    public void deleteTask(Long id) {
        getTaskById(id);
        taskRepository.deleteById(id);
    }

    // 7. GET TASKS BY STATUS
    public List<Task> getTasksByStatus(TaskStatus status) {
        return taskRepository.findByStatus(status);
    }

    // 8. GET TASKS BY USER ID
    public List<Task> getTasksByUserId(Long userId) {

        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException(
                    "User not found with ID: " + userId);
        }

        return taskRepository.findByUserId(userId);
    }
}

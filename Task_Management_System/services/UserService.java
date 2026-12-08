
package com.example.Task_Management_System.services;

import com.example.Task_Management_System.dto.UserRequest;
import com.example.Task_Management_System.dto.UserPatchRequest;

import com.example.Task_Management_System.exception.DuplicateResourceException;
import com.example.Task_Management_System.exception.ResourceNotFoundException;

import com.example.Task_Management_System.model.User;

import com.example.Task_Management_System.repository.UserRepository;
import com.example.Task_Management_System.repository.TaskRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final TaskRepository taskRepository;

    // Constructor Injection
    public UserService(UserRepository userRepository,
                       TaskRepository taskRepository) {

        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
    }

    // 1. CREATE USER
    public User createUser(UserRequest request) {

        // Check duplicate email
        if (userRepository.existsByEmail(request.getEmail())) {

            throw new DuplicateResourceException(
                    "Email already exists");
        }

        // Create User object
        User user = new User(
                null,
                request.getName(),
                request.getEmail()
        );

        // Save user
        return userRepository.save(user);
    }

    // 2. GET ALL USERS
    public List<User> getAllUsers() {

        return userRepository.findAll();
    }

    // 3. GET USER BY ID
    public User getUserById(Long id) {

        User user = userRepository.findById(id);

        if (user == null) {

            throw new ResourceNotFoundException(
                    "User not found with ID: " + id);
        }

        return user;
    }

    // 4. UPDATE USER - PUT
    public User updateUser(Long id, UserRequest request) {

        // Check whether user exists
        User user = getUserById(id);

        // Check duplicate email
        if (userRepository.existsByEmailAndNotId(
                request.getEmail(), id)) {

            throw new DuplicateResourceException(
                    "Email already belongs to another user");
        }

        // Update all fields
        user.setName(request.getName());
        user.setEmail(request.getEmail());

        return userRepository.save(user);
    }

    // 5. PARTIAL UPDATE USER - PATCH
    public User patchUser(Long id, UserPatchRequest request) {

        // Check whether user exists
        User user = getUserById(id);

        // Update name only if provided
        if (request.getName() != null) {

            if (request.getName().isBlank()) {
                throw new IllegalArgumentException(
                        "Name cannot be blank");
            }

            user.setName(request.getName());
        }

        // Update email only if provided
        if (request.getEmail() != null) {

            if (request.getEmail().isBlank()) {
                throw new IllegalArgumentException(
                        "Email cannot be blank");
            }

            if (userRepository.existsByEmailAndNotId(
                    request.getEmail(), id)) {

                throw new DuplicateResourceException(
                        "Email already belongs to another user");
            }

            user.setEmail(request.getEmail());
        }

        return userRepository.save(user);
    }

    // 6. DELETE USER
    public void deleteUser(Long id) {

        getUserById(id);

        if (taskRepository.hasActiveTasks(id)) {
            throw new DuplicateResourceException(
                    "Cannot delete user because pending or in-progress tasks exist"
            );
        }

        userRepository.deleteById(id);
    }
}

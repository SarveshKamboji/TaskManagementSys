package com.example.Task_Management_System.repository;

import com.example.Task_Management_System.model.Task;
import com.example.Task_Management_System.model.TaskStatus;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class TaskRepository {
    private final ConcurrentHashMap<Long,Task> tasks = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator= new AtomicLong();

    public Task save(Task task) {
        if (task.getTaskId()==null) {
            task.setTaskId(idGenerator.incrementAndGet());
        }
        tasks.put(task.getTaskId(),task);
        return task;
    }

    public Task findById(Long id) {
        return tasks.get(id);
    }

    public List<Task> findAll() {
        return List.copyOf(tasks.values());
    }

    public boolean existsById(Long id) {
        return tasks.containsKey(id);
    }

    public List<Task> findByStatus(TaskStatus status) {
        return tasks.values()
                .stream()
                .filter(task -> task.getStatus() == status) //
                .toList();
    }

    public List<Task> findByUserId(Long userId) {
        return tasks.values()
                .stream()
                .filter(task -> task.getUserId().equals(userId))
                .toList();
    }

    public boolean existsByUserId(Long userId) {
        return tasks.values()
                .stream()
                .anyMatch(task->task.getUserId().equals(userId));
    }

    public boolean hasActiveTasks(Long userId) {
        return tasks.values()
                .stream()
                .anyMatch(task ->
                        task.getUserId().equals(userId) &&
                                (task.getStatus() == TaskStatus.PENDING ||
                                        task.getStatus() == TaskStatus.IN_PROGRESS)
                );
    }

    public void deleteById(Long id) {
        tasks.remove(id);
    }
}

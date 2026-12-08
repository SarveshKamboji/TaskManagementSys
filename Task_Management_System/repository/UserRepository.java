package com.example.Task_Management_System.repository;

import org.springframework.stereotype.Repository;

import com.example.Task_Management_System.model.User;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
@Repository
public class UserRepository {
    private final ConcurrentHashMap<Long,User> users = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    public User save(User user) {
        if (user.getUserId()==null) {
            user.setUserId(idGenerator.incrementAndGet());
        }
        users.put(user.getUserId(),user);
        return user;
    }
    public List<User> findAll() {
        return List.copyOf(users.values());
    }

    public User findById(Long id) {
        return users.get(id);
    }

    public boolean existsById(Long id) {
        return users.containsKey(id);
    }

    public boolean existsByEmail(String email) {
        return users.values().stream()
                .anyMatch(user -> user.getEmail().equalsIgnoreCase(email));
    }

    public boolean existsByEmailAndNotId(String email,Long id) {
        return users.values().stream()
                .anyMatch(user -> user.getEmail().equalsIgnoreCase(email)
                        && !user.getUserId().equals(id));
    }
    public void deleteById(Long id) {
        users.remove(id);
    }
}

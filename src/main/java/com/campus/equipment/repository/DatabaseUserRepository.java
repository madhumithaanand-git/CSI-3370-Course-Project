package com.campus.equipment.repository;

import com.campus.equipment.model.Faculty;
import com.campus.equipment.model.Staff;
import com.campus.equipment.model.Student;
import com.campus.equipment.model.User;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class DatabaseUserRepository implements IUserRepository {

    private final Map<Long, User> users = new ConcurrentHashMap<>();

    public DatabaseUserRepository() {
        users.put(1L, new Student(1L, "Alex Student", "alex@oakland.edu"));
        users.put(2L, new Faculty(2L, "Dr. Sarah Faculty", "sarah@oakland.edu"));
        users.put(3L, new Staff(3L, "Sam Staff", "sam@oakland.edu"));
    }

    @Override
    public Optional<User> findById(Long userId) {
        if (userId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(users.get(userId));
    }
}

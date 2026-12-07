package com.campus.equipment.config;

import com.campus.equipment.model.Role;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class RoleLimitConfig {

    private final int studentLimit;
    private final int facultyLimit;

    public RoleLimitConfig(
            @Value("${campus.limits.student:3}") int studentLimit,
            @Value("${campus.limits.faculty:5}") int facultyLimit) {
        this.studentLimit = studentLimit;
        this.facultyLimit = facultyLimit;
    }

    public int getStudentLimit() {
        return studentLimit;
    }

    public int getFacultyLimit() {
        return facultyLimit;
    }

    public int getMaxActiveLimit(Role role) {
        if (role == Role.FACULTY) {
            return facultyLimit;
        }
        if (role == Role.STUDENT) {
            return studentLimit;
        }
        return Integer.MAX_VALUE;
    }
}

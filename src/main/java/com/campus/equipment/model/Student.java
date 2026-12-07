package com.campus.equipment.model;

public class Student extends User {

    public Student(Long id, String name, String email) {
        super(id, name, email, Role.STUDENT);
    }
}

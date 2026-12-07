package com.campus.equipment.model;

public class Faculty extends User {

    public Faculty(Long id, String name, String email) {
        super(id, name, email, Role.FACULTY);
    }
}

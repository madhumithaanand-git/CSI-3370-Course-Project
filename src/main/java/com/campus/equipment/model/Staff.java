package com.campus.equipment.model;

public class Staff extends User {

    public Staff(Long id, String name, String email) {
        super(id, name, email, Role.STAFF);
    }
}

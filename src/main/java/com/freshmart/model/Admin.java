package com.freshmart.model;

// admin account
public class Admin extends User {

    // create admin
    public Admin(String id, String fullName, String email, String passwordHash) {
        super(id, fullName, email, passwordHash);
    }

    // admin role
    @Override
    public Role getRole() {
        return Role.ADMIN;
    }
}

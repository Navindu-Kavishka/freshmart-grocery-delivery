package com.freshmart.model;

import java.util.Objects;

// base user account for customers and admins
public abstract class User {

    private String id;
    private String fullName;
    private String email;
    private String passwordHash;

    // create user
    protected User(String id, String fullName, String email, String passwordHash) {
        this.id = id;
        setFullName(fullName);
        this.email = Objects.requireNonNull(email, "email");
        this.passwordHash = passwordHash;
    }

    // user role
    public abstract Role getRole();

    // user getters
    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    // set ID after first save
    public void assignId(String id) {
        if (this.id != null) {
            throw new IllegalStateException("User already has an ID");
        }
        this.id = Objects.requireNonNull(id, "id");
    }

    // update full name
    public void setFullName(String name) {
        this.fullName = Objects.requireNonNull(name, "fullName");
    }

    // update password hash
    public void setPasswordHash(String hash) {
        this.passwordHash = Objects.requireNonNull(hash, "passwordHash");
    }

    // user label
    @Override
    public String toString() {
        return fullName + " <" + email + ">";
    }
}

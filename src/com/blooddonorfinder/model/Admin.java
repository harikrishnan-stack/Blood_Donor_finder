package com.blooddonorfinder.model;

/**
 * Represents an administrator account capable of managing donors and blood requests.
 */
public class Admin extends Person {

    private String username;

    public Admin(String id, String name, String phoneNumber, String username) {
        super(id, name, phoneNumber);
        this.username = username;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    @Override
    public String getRole() {
        return "Admin";
    }
}

package com.blooddonorfinder.model;

/**
 * Abstract base class representing any person interacting with the Blood Donor Finder system.
 */
public abstract class Person {

    private String id;
    private String name;
    private String phoneNumber;

    protected Person(String id, String name, String phoneNumber) {
        this.id = id;
        this.name = name;
        this.phoneNumber = phoneNumber;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    /**
     * Returns the role label of this person (overridden by subclasses).
     */
    public abstract String getRole();
}

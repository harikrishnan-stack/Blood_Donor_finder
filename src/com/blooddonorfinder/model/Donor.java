package com.blooddonorfinder.model;

/**
 * Represents a registered blood donor in the directory.
 */
public class Donor extends Person {

    private int age;
    private String gender;
    private String bloodGroup;
    private String city;
    private boolean available;

    public Donor(String donorId, String fullName, int age, String gender,
                 String bloodGroup, String phoneNumber, String city, boolean available) {
        super(donorId, fullName, phoneNumber);
        this.age = age;
        this.gender = gender;
        this.bloodGroup = bloodGroup;
        this.city = city;
        this.available = available;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public String getAvailabilityText() {
        return available ? "Available" : "Not Available";
    }

    @Override
    public String getRole() {
        return "Donor";
    }

    @Override
    public String toString() {
        return getId() + " - " + getName() + " (" + bloodGroup + ", " + city + ")";
    }
}

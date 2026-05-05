package com.hospital.pharmacy.model;

public class Patient extends Person {
    private final int age;

    public Patient(String id, String name, int age) {
        super(id, name);
        this.age = age;
    }

    public int getAge() {
        return age;
    }

    @Override
    public String getRole() {
        return "Patient";
    }
}

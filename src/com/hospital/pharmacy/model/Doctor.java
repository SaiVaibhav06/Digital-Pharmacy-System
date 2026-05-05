package com.hospital.pharmacy.model;

public class Doctor extends Person {
    private final String specialization;

    public Doctor(String id, String name, String specialization) {
        super(id, name);
        this.specialization = specialization;
    }

    public String getSpecialization() {
        return specialization;
    }

    @Override
    public String getRole() {
        return "Doctor";
    }
}

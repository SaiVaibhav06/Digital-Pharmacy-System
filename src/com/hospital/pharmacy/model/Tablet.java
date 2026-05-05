package com.hospital.pharmacy.model;

public class Tablet extends Medicine {
    private final String strength;

    public Tablet(String medicineId, String name, double price, int stockQuantity, String strength) {
        super(medicineId, name, price, stockQuantity);
        this.strength = strength;
    }

    @Override
    public String getCategory() {
        return "Tablet";
    }

    @Override
    public String getStrength() {
        return strength;
    }
}

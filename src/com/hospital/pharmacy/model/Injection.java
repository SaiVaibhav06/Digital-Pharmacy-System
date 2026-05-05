package com.hospital.pharmacy.model;

public class Injection extends Medicine {
    private final String vialStrength;

    public Injection(String medicineId, String name, double price, int stockQuantity, String vialStrength) {
        super(medicineId, name, price, stockQuantity);
        this.vialStrength = vialStrength;
    }

    @Override
    public String getCategory() {
        return "Injection";
    }

    @Override
    public String getStrength() {
        return vialStrength;
    }
}

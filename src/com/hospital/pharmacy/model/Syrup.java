package com.hospital.pharmacy.model;

public class Syrup extends Medicine {
    private final String bottleSize;

    public Syrup(String medicineId, String name, double price, int stockQuantity, String bottleSize) {
        super(medicineId, name, price, stockQuantity);
        this.bottleSize = bottleSize;
    }

    @Override
    public String getCategory() {
        return "Syrup";
    }

    @Override
    public String getStrength() {
        return bottleSize;
    }
}

package com.hospital.pharmacy.inventory;

public class InventoryRecord {
    private final String medicineId;
    private final String name;
    private final String category;
    private final String strength;
    private final double price;
    private final int stockQuantity;

    public InventoryRecord(String medicineId, String name, String category,
            String strength, double price, int stockQuantity) {
        this.medicineId = medicineId;
        this.name = name;
        this.category = category;
        this.strength = strength;
        this.price = price;
        this.stockQuantity = stockQuantity;
    }

    public String getMedicineId() {
        return medicineId;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public String getStrength() {
        return strength;
    }

    public double getPrice() {
        return price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }
}

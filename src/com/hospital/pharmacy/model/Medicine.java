package com.hospital.pharmacy.model;

public abstract class Medicine {
    private final String medicineId;
    private final String name;
    private final double price;
    private int stockQuantity;

    protected Medicine(String medicineId, String name, double price, int stockQuantity) {
        this.medicineId = medicineId;
        this.name = normalizeName(name);
        this.price = price;
        this.stockQuantity = stockQuantity;
    }

    public String getMedicineId() {
        return medicineId;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void reduceStock(int quantity) {
        stockQuantity -= quantity;
    }

    public abstract String getCategory();

    public abstract String getStrength();

    public static String normalizeName(String value) {
        return Person.formatName(value);
    }

    @Override
    public String toString() {
        return String.format("%s [%s] - %s, Stock: %d",
                name, getCategory(), getStrength(), stockQuantity);
    }
}

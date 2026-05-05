package com.hospital.pharmacy.inventory;

public interface Inventory extends StockCheckable, AutoCloseable {
    InventoryRecord[] listMedicines();

    InventoryRecord addMedicine(String name, String category, String strength, double price, int stockQuantity);

    @Override
    default void close() {
        // Default inventory implementations may not hold external resources.
    }
}

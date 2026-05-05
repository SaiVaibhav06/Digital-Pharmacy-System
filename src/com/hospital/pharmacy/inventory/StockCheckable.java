package com.hospital.pharmacy.inventory;

import com.hospital.pharmacy.exception.MedicineUnavailableException;

public interface StockCheckable {
    boolean isAvailable(String medicineName, int requiredQuantity);

    void dispense(String medicineName, int quantity) throws MedicineUnavailableException;
}

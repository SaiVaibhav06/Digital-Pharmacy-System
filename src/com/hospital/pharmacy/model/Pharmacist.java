package com.hospital.pharmacy.model;

import com.hospital.pharmacy.exception.MedicineUnavailableException;
import com.hospital.pharmacy.inventory.Inventory;

public class Pharmacist extends Person {
    private final Inventory inventory;

    public Pharmacist(String id, String name, Inventory inventory) {
        super(id, name);
        this.inventory = inventory;
    }

    public void dispense(Prescription prescription) throws MedicineUnavailableException {
        for (PrescriptionItem item : prescription.getItems()) {
            if (!inventory.isAvailable(item.getMedicineName(), item.getQuantity())) {
                throw new MedicineUnavailableException(
                        item.getMedicineName() + " is unavailable or has insufficient stock.");
            }
        }

        for (PrescriptionItem item : prescription.getItems()) {
            inventory.dispense(item.getMedicineName(), item.getQuantity());
        }
    }

    @Override
    public String getRole() {
        return "Pharmacist";
    }
}

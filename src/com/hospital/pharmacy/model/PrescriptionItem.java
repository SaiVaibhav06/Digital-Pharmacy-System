package com.hospital.pharmacy.model;

import com.hospital.pharmacy.exception.InvalidDosageException;

public class PrescriptionItem {
    private final String medicineName;
    private final String dosage;
    private final int quantity;

    public PrescriptionItem(String medicineName, String dosage, int quantity) throws InvalidDosageException {
        if (dosage == null || dosage.trim().isEmpty()) {
            throw new InvalidDosageException("Dosage cannot be blank for " + medicineName);
        }
        if (quantity <= 0) {
            throw new InvalidDosageException("Quantity must be positive for " + medicineName);
        }
        this.medicineName = Medicine.normalizeName(medicineName);
        this.dosage = dosage.trim().replaceAll("\\s+", " ");
        this.quantity = quantity;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public String getDosage() {
        return dosage;
    }

    public int getQuantity() {
        return quantity;
    }
}

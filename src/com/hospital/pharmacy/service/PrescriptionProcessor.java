package com.hospital.pharmacy.service;

import com.hospital.pharmacy.exception.MedicineUnavailableException;
import com.hospital.pharmacy.model.Pharmacist;
import com.hospital.pharmacy.model.Prescription;

public class PrescriptionProcessor {
    private final Pharmacist pharmacist;

    public PrescriptionProcessor(Pharmacist pharmacist) {
        this.pharmacist = pharmacist;
    }

    public void process(Prescription prescription) {
        System.out.println(prescription.printableSummary());
        try {
            pharmacist.dispense(prescription);
            System.out.println(Thread.currentThread().getName()
                    + " processed " + prescription.getPrescriptionId() + " successfully.\n");
        } catch (MedicineUnavailableException ex) {
            System.out.println(Thread.currentThread().getName()
                    + " could not process " + prescription.getPrescriptionId()
                    + ": " + ex.getMessage() + "\n");
        }
    }
}

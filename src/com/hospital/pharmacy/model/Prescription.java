package com.hospital.pharmacy.model;

import com.hospital.pharmacy.exception.InvalidDosageException;

public class Prescription {
    private static final int MAX_ITEMS = 10;

    private final String prescriptionId;
    private final Doctor doctor;
    private final Patient patient;
    private final PrescriptionItem[] items;
    private int itemCount;

    public Prescription(String prescriptionId, Doctor doctor, Patient patient) {
        this.prescriptionId = prescriptionId.trim().toUpperCase();
        this.doctor = doctor;
        this.patient = patient;
        this.items = new PrescriptionItem[MAX_ITEMS];
    }

    public void addMedicine(String medicineName, String dosage, int quantity) throws InvalidDosageException {
        if (itemCount == items.length) {
            throw new InvalidDosageException("Prescription item limit reached.");
        }
        items[itemCount] = new PrescriptionItem(medicineName, dosage, quantity);
        itemCount++;
    }

    public String getPrescriptionId() {
        return prescriptionId;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public Patient getPatient() {
        return patient;
    }

    public PrescriptionItem[] getItems() {
        PrescriptionItem[] copy = new PrescriptionItem[itemCount];
        for (int i = 0; i < itemCount; i++) {
            copy[i] = items[i];
        }
        return copy;
    }

    public String printableSummary() {
        StringBuilder output = new StringBuilder();
        output.append("\n================ DIGITAL PRESCRIPTION ================\n");
        output.append(String.format("Prescription ID : %s%n", prescriptionId));
        output.append(String.format("Doctor          : Dr. %s (%s)%n",
                doctor.getName(), doctor.getSpecialization()));
        output.append(String.format("Patient         : %s, Age %d%n",
                patient.getName(), patient.getAge()));
        output.append("------------------------------------------------------\n");
        output.append(String.format("%-20s %-22s %8s%n", "Medicine", "Dosage", "Quantity"));
        output.append("------------------------------------------------------\n");
        for (PrescriptionItem item : getItems()) {
            output.append(String.format("%-20s %-22s %8d%n",
                    item.getMedicineName(), item.getDosage(), item.getQuantity()));
        }
        output.append("======================================================\n");
        return output.toString();
    }
}

package com.hospital.pharmacy;

import com.hospital.pharmacy.exception.InvalidDosageException;
import com.hospital.pharmacy.inventory.Inventory;
import com.hospital.pharmacy.inventory.InMemoryInventory;
import com.hospital.pharmacy.inventory.JdbcInventory;
import com.hospital.pharmacy.model.Doctor;
import com.hospital.pharmacy.model.Medicine;
import com.hospital.pharmacy.model.Patient;
import com.hospital.pharmacy.model.Pharmacist;
import com.hospital.pharmacy.model.Prescription;
import com.hospital.pharmacy.model.Syrup;
import com.hospital.pharmacy.model.Tablet;
import com.hospital.pharmacy.service.PrescriptionProcessor;

public class Main {
    public static void main(String[] args) {
        boolean demoMode = args.length == 0 || "--demo".equalsIgnoreCase(args[0]);

        Inventory inventory = demoMode ? createDemoInventory() : createJdbcInventory();
        Pharmacist pharmacist = new Pharmacist("PH-101", "Anita Sharma", inventory);
        PrescriptionProcessor processor = new PrescriptionProcessor(pharmacist);

        try {
            Prescription[] prescriptions = createDemoPrescriptions();
            Thread[] workers = new Thread[prescriptions.length];

            for (int i = 0; i < prescriptions.length; i++) {
                Prescription prescription = prescriptions[i];
                workers[i] = new Thread(
                        () -> processor.process(prescription),
                        "Prescription-Worker-" + prescription.getPrescriptionId());
                workers[i].start();
            }

            for (Thread worker : workers) {
                worker.join();
            }
        } catch (InvalidDosageException ex) {
            System.out.println("Could not create prescription: " + ex.getMessage());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            System.out.println("Processing was interrupted.");
        } finally {
            inventory.close();
        }
    }

    public static Inventory createDemoInventory() {
        InMemoryInventory inventory = new InMemoryInventory();
        inventory.addMedicine(new Tablet("M001", "Paracetamol", 15.0, 30, "500mg"));
        inventory.addMedicine(new Syrup("M002", "Cough Syrup", 80.0, 4, "100ml"));
        inventory.addMedicine(new Tablet("M003", "Amoxicillin", 120.0, 10, "250mg"));
        return inventory;
    }

    public static Inventory createJdbcInventory() {
        String url = System.getenv().getOrDefault(
                "DB_URL",
                "jdbc:mysql://localhost:3306/hospital_pharmacy");
        String user = System.getenv().getOrDefault("DB_USER", "root");
        String password = System.getenv().getOrDefault("DB_PASSWORD", "root");
        return new JdbcInventory(url, user, password);
    }

    private static Prescription[] createDemoPrescriptions() throws InvalidDosageException {
        Doctor doctor = new Doctor("D-501", "Meera Rao", "General Medicine");
        Patient firstPatient = new Patient("P-1001", "Rahul Verma", 32);
        Patient secondPatient = new Patient("P-1002", "Sara Khan", 7);

        Prescription first = new Prescription("RX-001", doctor, firstPatient);
        first.addMedicine("Paracetamol", "1 tablet after food", 6);
        first.addMedicine("Amoxicillin", "1 capsule twice daily", 4);

        Prescription second = new Prescription("RX-002", doctor, secondPatient);
        second.addMedicine("Cough Syrup", "5ml twice daily", 2);
        second.addMedicine("Paracetamol", "half tablet after food", 10);

        Prescription third = new Prescription("RX-003", doctor, firstPatient);
        third.addMedicine("Cough Syrup", "10ml at night", 3);

        return new Prescription[] { first, second, third };
    }
}

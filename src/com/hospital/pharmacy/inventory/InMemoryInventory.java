package com.hospital.pharmacy.inventory;

import com.hospital.pharmacy.exception.MedicineUnavailableException;
import com.hospital.pharmacy.model.Injection;
import com.hospital.pharmacy.model.Medicine;
import com.hospital.pharmacy.model.Syrup;
import com.hospital.pharmacy.model.Tablet;

public class InMemoryInventory implements Inventory {
    private static final int MAX_MEDICINES = 50;

    private final Medicine[] medicines = new Medicine[MAX_MEDICINES];
    private int count;

    public void addMedicine(Medicine medicine) {
        if (count < medicines.length) {
            medicines[count] = medicine;
            count++;
        }
    }

    @Override
    public synchronized InventoryRecord addMedicine(
            String name, String category, String strength, double price, int stockQuantity) {
        validateNewMedicine(name, category, strength, price, stockQuantity);
        if (findByName(Medicine.normalizeName(name)) != null) {
            throw new IllegalArgumentException("Medicine already exists: " + name);
        }
        if (count == medicines.length) {
            throw new IllegalArgumentException("Inventory limit reached.");
        }

        String medicineId = nextMedicineId();
        Medicine medicine = createMedicine(medicineId, name, category, strength, price, stockQuantity);
        addMedicine(medicine);
        return new InventoryRecord(
                medicine.getMedicineId(),
                medicine.getName(),
                medicine.getCategory(),
                medicine.getStrength(),
                medicine.getPrice(),
                medicine.getStockQuantity());
    }

    @Override
    public synchronized InventoryRecord[] listMedicines() {
        InventoryRecord[] records = new InventoryRecord[count];
        for (int i = 0; i < count; i++) {
            Medicine medicine = medicines[i];
            records[i] = new InventoryRecord(
                    medicine.getMedicineId(),
                    medicine.getName(),
                    medicine.getCategory(),
                    medicine.getStrength(),
                    medicine.getPrice(),
                    medicine.getStockQuantity());
        }
        return records;
    }

    @Override
    public synchronized boolean isAvailable(String medicineName, int requiredQuantity) {
        Medicine medicine = findByName(medicineName);
        return medicine != null && medicine.getStockQuantity() >= requiredQuantity;
    }

    @Override
    public synchronized void dispense(String medicineName, int quantity) throws MedicineUnavailableException {
        Medicine medicine = findByName(medicineName);
        if (medicine == null) {
            throw new MedicineUnavailableException(medicineName + " is not found in inventory.");
        }
        if (medicine.getStockQuantity() < quantity) {
            throw new MedicineUnavailableException(
                    medicineName + " needs " + quantity + " units, but only "
                            + medicine.getStockQuantity() + " are available.");
        }
        medicine.reduceStock(quantity);
    }

    private Medicine findByName(String medicineName) {
        for (int i = 0; i < count; i++) {
            if (medicines[i].getName().equalsIgnoreCase(medicineName)) {
                return medicines[i];
            }
        }
        return null;
    }

    private String nextMedicineId() {
        int highest = 0;
        for (int i = 0; i < count; i++) {
            String id = medicines[i].getMedicineId();
            if (id != null && id.length() > 1 && id.charAt(0) == 'M') {
                highest = Math.max(highest, Integer.parseInt(id.substring(1)));
            }
        }
        return String.format("M%03d", highest + 1);
    }

    private Medicine createMedicine(
            String medicineId, String name, String category, String strength, double price, int stockQuantity) {
        if ("Syrup".equalsIgnoreCase(category)) {
            return new Syrup(medicineId, name, price, stockQuantity, strength);
        }
        if ("Injection".equalsIgnoreCase(category)) {
            return new Injection(medicineId, name, price, stockQuantity, strength);
        }
        return new Tablet(medicineId, name, price, stockQuantity, strength);
    }

    private void validateNewMedicine(
            String name, String category, String strength, double price, int stockQuantity) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Medicine name is required.");
        }
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Medicine category is required.");
        }
        if (strength == null || strength.trim().isEmpty()) {
            throw new IllegalArgumentException("Medicine strength is required.");
        }
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative.");
        }
        if (stockQuantity < 0) {
            throw new IllegalArgumentException("Stock cannot be negative.");
        }
    }
}

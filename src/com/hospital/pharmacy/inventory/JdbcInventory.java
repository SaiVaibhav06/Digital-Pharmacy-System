package com.hospital.pharmacy.inventory;

import com.hospital.pharmacy.exception.MedicineUnavailableException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class JdbcInventory implements Inventory {
    private final Connection connection;

    public JdbcInventory(String url, String user, String password) {
        try {
            connection = DriverManager.getConnection(url, user, password);
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not connect to MySQL: " + ex.getMessage(), ex);
        }
    }

    @Override
    public synchronized InventoryRecord[] listMedicines() {
        String sql = "SELECT medicine_id, name, category, strength, price, stock_quantity "
                + "FROM medicines ORDER BY name";
        try (PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()) {
            InventoryRecord[] records = new InventoryRecord[100];
            int count = 0;
            while (resultSet.next() && count < records.length) {
                records[count] = new InventoryRecord(
                        resultSet.getString("medicine_id"),
                        resultSet.getString("name"),
                        resultSet.getString("category"),
                        resultSet.getString("strength"),
                        resultSet.getDouble("price"),
                        resultSet.getInt("stock_quantity"));
                count++;
            }

            InventoryRecord[] copy = new InventoryRecord[count];
            for (int i = 0; i < count; i++) {
                copy[i] = records[i];
            }
            return copy;
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not load inventory: " + ex.getMessage(), ex);
        }
    }

    @Override
    public synchronized InventoryRecord addMedicine(
            String name, String category, String strength, double price, int stockQuantity) {
        validateNewMedicine(name, category, strength, price, stockQuantity);
        String medicineId = nextMedicineId();
        String sql = "INSERT INTO medicines "
                + "(medicine_id, name, category, strength, price, stock_quantity) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, medicineId);
            statement.setString(2, normalizeWords(name));
            statement.setString(3, normalizeWords(category));
            statement.setString(4, strength.trim());
            statement.setDouble(5, price);
            statement.setInt(6, stockQuantity);
            statement.executeUpdate();
            return new InventoryRecord(
                    medicineId,
                    normalizeWords(name),
                    normalizeWords(category),
                    strength.trim(),
                    price,
                    stockQuantity);
        } catch (SQLException ex) {
            if (ex.getMessage() != null && ex.getMessage().toLowerCase().contains("duplicate")) {
                throw new IllegalArgumentException("Medicine already exists: " + name);
            }
            throw new IllegalStateException("Could not add medicine: " + ex.getMessage(), ex);
        }
    }

    @Override
    public synchronized boolean isAvailable(String medicineName, int requiredQuantity) {
        String sql = "SELECT stock_quantity FROM medicines WHERE LOWER(name) = LOWER(?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, medicineName);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() && resultSet.getInt("stock_quantity") >= requiredQuantity;
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Stock check failed: " + ex.getMessage(), ex);
        }
    }

    @Override
    public synchronized void dispense(String medicineName, int quantity) throws MedicineUnavailableException {
        if (!isAvailable(medicineName, quantity)) {
            throw new MedicineUnavailableException(medicineName + " is unavailable or has insufficient stock.");
        }

        String sql = "UPDATE medicines SET stock_quantity = stock_quantity - ? WHERE LOWER(name) = LOWER(?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, quantity);
            statement.setString(2, medicineName);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException("Stock update failed: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void close() {
        try {
            if (connection != null) {
                connection.close();
            }
        } catch (SQLException ex) {
            System.out.println("Could not close database connection: " + ex.getMessage());
        }
    }

    private String nextMedicineId() {
        String sql = "SELECT medicine_id FROM medicines WHERE medicine_id LIKE 'M%' "
                + "ORDER BY CAST(SUBSTRING(medicine_id, 2) AS UNSIGNED) DESC LIMIT 1";
        try (PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                String id = resultSet.getString("medicine_id");
                int number = Integer.parseInt(id.substring(1));
                return String.format("M%03d", number + 1);
            }
            return "M001";
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not generate medicine id: " + ex.getMessage(), ex);
        }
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

    private String normalizeWords(String value) {
        String[] words = value.trim().replaceAll("\\s+", " ").toLowerCase().split(" ");
        StringBuilder result = new StringBuilder();
        for (String word : words) {
            result.append(Character.toUpperCase(word.charAt(0)))
                    .append(word.substring(1))
                    .append(" ");
        }
        return result.toString().trim();
    }
}

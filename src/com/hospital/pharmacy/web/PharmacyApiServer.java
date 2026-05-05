package com.hospital.pharmacy.web;

import com.hospital.pharmacy.Main;
import com.hospital.pharmacy.exception.InvalidDosageException;
import com.hospital.pharmacy.exception.MedicineUnavailableException;
import com.hospital.pharmacy.inventory.InMemoryInventory;
import com.hospital.pharmacy.inventory.Inventory;
import com.hospital.pharmacy.inventory.InventoryRecord;
import com.hospital.pharmacy.model.Doctor;
import com.hospital.pharmacy.model.Patient;
import com.hospital.pharmacy.model.Pharmacist;
import com.hospital.pharmacy.model.Prescription;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;

public class PharmacyApiServer {
    private Inventory inventory;
    private Pharmacist pharmacist;

    public static void main(String[] args) throws IOException {
        boolean demoMode = args.length == 0 || "--demo".equalsIgnoreCase(args[0]);
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));

        Inventory inventory = demoMode ? Main.createDemoInventory() : Main.createJdbcInventory();
        new PharmacyApiServer(inventory).start(port);
    }

    public PharmacyApiServer(Inventory inventory) {
        this.inventory = inventory;
        this.pharmacist = new Pharmacist("PH-101", "Anita Sharma", inventory);
    }

    public void start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/medicines", this::handleMedicines);
        server.createContext("/api/prescriptions", this::handlePrescriptions);
        server.createContext("/api/demo/reset", this::handleDemoReset);
        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();

        System.out.println("Pharmacy API running on http://localhost:" + port);
        System.out.println("Use React frontend with VITE_API_URL=http://localhost:" + port);
    }

    private void handleMedicines(HttpExchange exchange) throws IOException {
        if (handleOptions(exchange)) {
            return;
        }
        if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            send(exchange, 200, JsonUtil.medicinesToJson(inventory.listMedicines()));
            return;
        }
        if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            handleCreateMedicine(exchange);
            return;
        }

        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            send(exchange, 405, JsonUtil.errorToJson("Method not allowed."));
        }
    }

    private void handleCreateMedicine(HttpExchange exchange) throws IOException {
        try {
            Map<String, Object> request = JsonUtil.parseObject(readBody(exchange));
            InventoryRecord medicine = inventory.addMedicine(
                    JsonUtil.asString(request, "name"),
                    JsonUtil.asString(request, "category"),
                    JsonUtil.asString(request, "strength"),
                    JsonUtil.asDouble(request, "price"),
                    JsonUtil.asInt(request, "stockQuantity"));
            send(exchange, 201, JsonUtil.medicineToJson(medicine));
        } catch (IllegalArgumentException ex) {
            send(exchange, 400, JsonUtil.errorToJson(ex.getMessage()));
        } catch (IllegalStateException ex) {
            send(exchange, 500, JsonUtil.errorToJson(ex.getMessage()));
        }
    }

    private void handlePrescriptions(HttpExchange exchange) throws IOException {
        if (handleOptions(exchange)) {
            return;
        }
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            send(exchange, 405, JsonUtil.errorToJson("Method not allowed."));
            return;
        }

        try {
            Prescription prescription = prescriptionFromRequest(readBody(exchange));
            String[] processingError = new String[1];
            Thread worker = new Thread(() -> {
                try {
                    pharmacist.dispense(prescription);
                } catch (MedicineUnavailableException ex) {
                    processingError[0] = ex.getMessage();
                }
            }, "Web-Prescription-" + prescription.getPrescriptionId());

            worker.start();
            worker.join();

            if (processingError[0] != null) {
                throw new ProcessingFailedException(processingError[0]);
            }

            send(exchange, 200, JsonUtil.processedPrescriptionToJson(
                    prescription,
                    "processed",
                    "Prescription processed and stock updated."));
        } catch (ProcessingFailedException ex) {
            send(exchange, 409, JsonUtil.errorToJson(ex.getMessage()));
        } catch (InvalidDosageException | IllegalArgumentException ex) {
            send(exchange, 400, JsonUtil.errorToJson(ex.getMessage()));
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            send(exchange, 500, JsonUtil.errorToJson("Prescription processing was interrupted."));
        }
    }

    private void handleDemoReset(HttpExchange exchange) throws IOException {
        if (handleOptions(exchange)) {
            return;
        }
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            send(exchange, 405, JsonUtil.errorToJson("Method not allowed."));
            return;
        }
        if (!(inventory instanceof InMemoryInventory)) {
            send(exchange, 400, JsonUtil.errorToJson("Reset is available only in demo mode."));
            return;
        }
        inventory = Main.createDemoInventory();
        pharmacist = new Pharmacist("PH-101", "Anita Sharma", inventory);
        send(exchange, 200, JsonUtil.messageToJson("Demo inventory reset."));
    }

    private Prescription prescriptionFromRequest(String body) throws InvalidDosageException {
        Map<String, Object> request = JsonUtil.parseObject(body);
        Doctor doctor = new Doctor(
                JsonUtil.asString(request, "doctorId"),
                JsonUtil.asString(request, "doctorName"),
                JsonUtil.asString(request, "specialization"));
        Patient patient = new Patient(
                JsonUtil.asString(request, "patientId"),
                JsonUtil.asString(request, "patientName"),
                JsonUtil.asInt(request, "patientAge"));
        Prescription prescription = new Prescription(
                JsonUtil.asString(request, "prescriptionId"),
                doctor,
                patient);

        List<Map<String, Object>> items = JsonUtil.asObjectList(request, "items");
        if (items.isEmpty()) {
            throw new InvalidDosageException("Add at least one medicine.");
        }
        for (Map<String, Object> item : items) {
            prescription.addMedicine(
                    JsonUtil.asString(item, "medicineName"),
                    JsonUtil.asString(item, "dosage"),
                    JsonUtil.asInt(item, "quantity"));
        }
        return prescription;
    }

    private boolean handleOptions(HttpExchange exchange) throws IOException {
        addCorsHeaders(exchange);
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            return true;
        }
        return false;
    }

    private String readBody(HttpExchange exchange) throws IOException {
        try (InputStream inputStream = exchange.getRequestBody()) {
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private void send(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        addCorsHeaders(exchange);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream outputStream = exchange.getResponseBody()) {
            outputStream.write(bytes);
        }
    }

    private void addCorsHeaders(HttpExchange exchange) {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET,POST,OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
    }

    private static class ProcessingFailedException extends RuntimeException {
        ProcessingFailedException(String message) {
            super(message);
        }
    }
}

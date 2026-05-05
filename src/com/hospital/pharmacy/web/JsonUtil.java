package com.hospital.pharmacy.web;

import com.hospital.pharmacy.inventory.InventoryRecord;
import com.hospital.pharmacy.model.Prescription;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class JsonUtil {
    private JsonUtil() {
    }

    public static String medicinesToJson(InventoryRecord[] medicines) {
        StringBuilder json = new StringBuilder();
        json.append("[");
        for (int i = 0; i < medicines.length; i++) {
            if (i > 0) {
                json.append(",");
            }
            json.append(medicineToJson(medicines[i]));
        }
        json.append("]");
        return json.toString();
    }

    public static String medicineToJson(InventoryRecord medicine) {
        return "{"
                + field("medicineId", medicine.getMedicineId()) + ","
                + field("name", medicine.getName()) + ","
                + field("category", medicine.getCategory()) + ","
                + field("strength", medicine.getStrength()) + ","
                + numberField("price", medicine.getPrice()) + ","
                + numberField("stockQuantity", medicine.getStockQuantity())
                + "}";
    }

    public static String processedPrescriptionToJson(Prescription prescription, String status, String message) {
        return "{"
                + field("prescriptionId", prescription.getPrescriptionId()) + ","
                + field("status", status) + ","
                + field("message", message) + ","
                + field("summary", prescription.printableSummary())
                + "}";
    }

    public static String errorToJson(String message) {
        return "{" + field("error", message) + "}";
    }

    public static String messageToJson(String message) {
        return "{" + field("message", message) + "}";
    }

    public static Map<String, Object> parseObject(String json) {
        return new Parser(json).parseObject();
    }

    public static String asString(Map<String, Object> object, String key) {
        Object value = object.get(key);
        return value == null ? "" : String.valueOf(value);
    }

    public static int asInt(Map<String, Object> object, String key) {
        Object value = object.get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return Integer.parseInt(String.valueOf(value));
    }

    public static double asDouble(Map<String, Object> object, String key) {
        Object value = object.get(key);
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        return Double.parseDouble(String.valueOf(value));
    }

    @SuppressWarnings("unchecked")
    public static List<Map<String, Object>> asObjectList(Map<String, Object> object, String key) {
        Object value = object.get(key);
        if (value instanceof List<?>) {
            return (List<Map<String, Object>>) value;
        }
        return new ArrayList<>();
    }

    private static String field(String name, String value) {
        return "\"" + escape(name) + "\":\"" + escape(value) + "\"";
    }

    private static String numberField(String name, double value) {
        return "\"" + escape(name) + "\":" + value;
    }

    private static String numberField(String name, int value) {
        return "\"" + escape(name) + "\":" + value;
    }

    private static String escape(String value) {
        return value == null ? "" : value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n");
    }

    private static final class Parser {
        private final String input;
        private int index;

        Parser(String input) {
            this.input = input == null ? "" : input;
        }

        Map<String, Object> parseObject() {
            skipWhitespace();
            expect('{');
            Map<String, Object> object = new LinkedHashMap<>();
            skipWhitespace();
            if (peek() == '}') {
                index++;
                return object;
            }
            while (true) {
                String key = parseString();
                skipWhitespace();
                expect(':');
                Object value = parseValue();
                object.put(key, value);
                skipWhitespace();
                char next = peek();
                if (next == ',') {
                    index++;
                } else if (next == '}') {
                    index++;
                    return object;
                } else {
                    throw new IllegalArgumentException("Invalid JSON object.");
                }
            }
        }

        private List<Object> parseArray() {
            expect('[');
            List<Object> values = new ArrayList<>();
            skipWhitespace();
            if (peek() == ']') {
                index++;
                return values;
            }
            while (true) {
                values.add(parseValue());
                skipWhitespace();
                char next = peek();
                if (next == ',') {
                    index++;
                } else if (next == ']') {
                    index++;
                    return values;
                } else {
                    throw new IllegalArgumentException("Invalid JSON array.");
                }
            }
        }

        private Object parseValue() {
            skipWhitespace();
            char current = peek();
            if (current == '"') {
                return parseString();
            }
            if (current == '{') {
                return parseObject();
            }
            if (current == '[') {
                return parseArray();
            }
            return parseNumber();
        }

        private String parseString() {
            expect('"');
            StringBuilder value = new StringBuilder();
            while (index < input.length()) {
                char current = input.charAt(index++);
                if (current == '"') {
                    return value.toString();
                }
                if (current == '\\' && index < input.length()) {
                    char escaped = input.charAt(index++);
                    if (escaped == 'n') {
                        value.append('\n');
                    } else if (escaped == 'r') {
                        value.append('\r');
                    } else {
                        value.append(escaped);
                    }
                } else {
                    value.append(current);
                }
            }
            throw new IllegalArgumentException("Unclosed JSON string.");
        }

        private Number parseNumber() {
            int start = index;
            while (index < input.length()) {
                char current = input.charAt(index);
                if (!Character.isDigit(current) && current != '.' && current != '-') {
                    break;
                }
                index++;
            }
            String raw = input.substring(start, index);
            if (raw.contains(".")) {
                return Double.parseDouble(raw);
            }
            return Integer.parseInt(raw);
        }

        private void expect(char expected) {
            skipWhitespace();
            if (peek() != expected) {
                throw new IllegalArgumentException("Expected '" + expected + "'.");
            }
            index++;
        }

        private char peek() {
            if (index >= input.length()) {
                return '\0';
            }
            return input.charAt(index);
        }

        private void skipWhitespace() {
            while (index < input.length() && Character.isWhitespace(input.charAt(index))) {
                index++;
            }
        }
    }
}

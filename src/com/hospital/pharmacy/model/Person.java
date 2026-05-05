package com.hospital.pharmacy.model;

public abstract class Person {
    private final String id;
    private final String name;

    protected Person(String id, String name) {
        this.id = id;
        this.name = formatName(name);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public abstract String getRole();

    public static String formatName(String value) {
        String trimmed = value == null ? "" : value.trim().replaceAll("\\s+", " ");
        if (trimmed.isEmpty()) {
            return "Unknown";
        }

        String[] words = trimmed.toLowerCase().split(" ");
        StringBuilder formatted = new StringBuilder();
        for (String word : words) {
            formatted.append(Character.toUpperCase(word.charAt(0)))
                    .append(word.substring(1))
                    .append(" ");
        }
        return formatted.toString().trim();
    }
}

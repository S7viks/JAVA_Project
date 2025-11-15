package com.example.dataprocessing.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * DataModel class representing a data entry.
 * Demonstrates OOP concepts with encapsulation and data modeling.
 */
public class DataModel {
    private int id;
    private String category;
    private double value;
    private LocalDateTime timestamp;
    private String description;

    // Default constructor
    public DataModel() {
        this.timestamp = LocalDateTime.now();
    }

    // Parameterized constructor
    public DataModel(String category, double value, String description) {
        this.category = category;
        this.value = value;
        this.description = description;
        this.timestamp = LocalDateTime.now();
    }

    // Full constructor
    public DataModel(int id, String category, double value, LocalDateTime timestamp, String description) {
        this.id = id;
        this.category = category;
        this.value = value;
        this.timestamp = timestamp;
        this.description = description;
    }

    // Getters and Setters (Encapsulation)
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = value;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DataModel dataModel = (DataModel) o;
        return id == dataModel.id &&
               Double.compare(dataModel.value, value) == 0 &&
               Objects.equals(category, dataModel.category) &&
               Objects.equals(timestamp, dataModel.timestamp) &&
               Objects.equals(description, dataModel.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, category, value, timestamp, description);
    }

    @Override
    public String toString() {
        return "DataModel{" +
               "id=" + id +
               ", category='" + category + '\'' +
               ", value=" + value +
               ", timestamp=" + timestamp +
               ", description='" + description + '\'' +
               '}';
    }
}


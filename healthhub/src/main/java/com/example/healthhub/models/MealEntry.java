package com.example.healthhub.models;

public class MealEntry {
    private int id;
    private String mealType;
    private String details;
    private long timestamp;
    private int calories;

    public MealEntry(int id, String mealType, String details, long timestamp, int calories) {
        this.id = id;
        this.mealType = mealType;
        this.details = details;
        this.timestamp = timestamp;
        this.calories = calories;
    }

    public int getId() {
        return id;
    }

    public String getMealType() {
        return mealType;
    }

    public String getDetails() {
        return details;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public int getCalories() {
        return calories;
    }
}
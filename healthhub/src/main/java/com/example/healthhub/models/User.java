package com.example.healthhub.models;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * User entity represents a registered user in the application.
 * It contains basic user information such as email, password (hashed), name, etc.
 * The email column is indexed and unique to ensure no duplicate accounts.
 */
@Entity(tableName = "users", indices = {@Index(value = {"email"}, unique = true)})
public class User {

    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "email")
    private String email;

    @ColumnInfo(name = "password")
    private String password; // This should be stored as a hash, not plain text

    @ColumnInfo(name = "name")
    private String name;

    @ColumnInfo(name = "height_cm")
    private float heightCm;

    @ColumnInfo(name = "weight_kg")
    private float weightKg;

    @ColumnInfo(name = "age")
    private int age;

    @ColumnInfo(name = "gender")
    private String gender;

    @ColumnInfo(name = "creation_time")
    private long creationTime;

    @ColumnInfo(name = "last_login_time")
    private long lastLoginTime;

    /**
     * Default constructor required by Room
     */
    public User() {
    }

    /**
     * Constructor for creating a new User with basic information.
     *
     * @param email The user's email address (unique identifier)
     * @param password The user's password (should be hashed before storage)
     * @param name The user's display name
     */
    public User(String email, String password, String name) {
        this.email = email;
        this.password = password;
        this.name = name;
        this.creationTime = System.currentTimeMillis();
        this.lastLoginTime = System.currentTimeMillis();
    }

    /**
     * Full constructor for creating a User with all information.
     */
    public User(String email, String password, String name, float heightCm,
                float weightKg, int age, String gender) {
        this.email = email;
        this.password = password;
        this.name = name;
        this.heightCm = heightCm;
        this.weightKg = weightKg;
        this.age = age;
        this.gender = gender;
        this.creationTime = System.currentTimeMillis();
        this.lastLoginTime = System.currentTimeMillis();
    }

    // Getters and Setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public float getHeightCm() {
        return heightCm;
    }

    public void setHeightCm(float heightCm) {
        this.heightCm = heightCm;
    }

    public float getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(float weightKg) {
        this.weightKg = weightKg;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public long getCreationTime() {
        return creationTime;
    }

    public void setCreationTime(long creationTime) {
        this.creationTime = creationTime;
    }

    public long getLastLoginTime() {
        return lastLoginTime;
    }

    public void setLastLoginTime(long lastLoginTime) {
        this.lastLoginTime = lastLoginTime;
    }

    /**
     * Updates the last login time to the current time.
     */
    public void updateLoginTime() {
        this.lastLoginTime = System.currentTimeMillis();
    }
}
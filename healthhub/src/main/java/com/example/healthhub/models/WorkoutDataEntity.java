package com.example.healthhub.models;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * WorkoutDataEntity represents a single record of workout data stored in the Room database.
 * Each instance of this class holds various metrics related to a workout session,
 * such as the activity type, timestamps for start and end, and performance metrics such as calories,
 * distance, speed, heart rate, and strength training details.
 *
 * This class is annotated with @Entity so that Room creates a table named "workouts".
 */
@Entity(tableName = "workouts")
public class WorkoutDataEntity {

    // The primary key of the workouts table. Set to auto-generate to ensure uniqueness.
    @PrimaryKey(autoGenerate = true)
    public int id;

    // Column storing the type of activity, e.g., "Running" or "Squats".
    @ColumnInfo(name = "activity_type")
    public String activityType;

    // Column storing the start time of the workout in milliseconds.
    @ColumnInfo(name = "start_time")
    public long startTime;

    // Column storing the end time of the workout in milliseconds.
    @ColumnInfo(name = "end_time")
    public long endTime;

    // Column storing the count of squats performed; relevant for squat sessions.
    @ColumnInfo(name = "squat_count")
    public int squatCount;

    // Column storing the number of calories burned during the workout.
    @ColumnInfo(name = "calories")
    public float calories;

    // Column storing the total distance covered (in meters) during a workout.
    @ColumnInfo(name = "total_distance")
    public float totalDistance;

    // Column storing the average speed (e.g., km/h) during the workout.
    @ColumnInfo(name = "speed")
    public float speed;

    // Column storing the heart rate recorded during the workout.
    @ColumnInfo(name = "heart_rate")
    public int heartRate;

    // Column storing the number of sets for strength training workouts.
    @ColumnInfo(name = "sets")
    public int sets;

    // Column storing the number of repetitions per set in strength workouts.
    @ColumnInfo(name = "reps_per_set")
    public int repsPerSet;

    // Column storing the total number of repetitions performed (often sets * repsPerSet).
    @ColumnInfo(name = "total_reps")
    public int totalReps;

    /**
     * Constructor for creating a new WorkoutDataEntity.
     *
     * @param activityType  The type of the workout (e.g., Running, Squats).
     * @param startTime     The start time of the workout (in milliseconds).
     * @param endTime       The end time of the workout (in milliseconds).
     * @param squatCount    The number of squats performed (if applicable).
     * @param calories      The calories burned during the workout.
     * @param totalDistance The total distance covered (in meters).
     * @param speed         The average speed during the workout.
     * @param heartRate     The heart rate measured during the workout.
     * @param sets          The number of sets performed (for strength workouts).
     * @param repsPerSet    The number of repetitions per set.
     * @param totalReps     The total number of repetitions performed.
     */
    public WorkoutDataEntity(String activityType, long startTime, long endTime,
                             int squatCount, float calories, float totalDistance,
                             float speed, int heartRate, int sets, int repsPerSet, int totalReps) {
        this.activityType = activityType;
        this.startTime = startTime;
        this.endTime = endTime;
        this.squatCount = squatCount;
        this.calories = calories;
        this.totalDistance = totalDistance;
        this.speed = speed;
        this.heartRate = heartRate;
        this.sets = sets;
        this.repsPerSet = repsPerSet;
        this.totalReps = totalReps;
    }

    // Getters and setters allow controlled access to private data if needed.

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getActivityType() {
        return activityType;
    }

    public void setActivityType(String activityType) {
        this.activityType = activityType;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public int getSquatCount() {
        return squatCount;
    }

    public void setSquatCount(int squatCount) {
        this.squatCount = squatCount;
    }

    public float getCalories() {
        return calories;
    }

    public void setCalories(float calories) {
        this.calories = calories;
    }

    public float getTotalDistance() {
        return totalDistance;
    }

    public void setTotalDistance(float totalDistance) {
        this.totalDistance = totalDistance;
    }

    public float getSpeed() {
        return speed;
    }

    public void setSpeed(float speed) {
        this.speed = speed;
    }

    public int getHeartRate() {
        return heartRate;
    }

    public void setHeartRate(int heartRate) {
        this.heartRate = heartRate;
    }

    public int getSets() {
        return sets;
    }

    public void setSets(int sets) {
        this.sets = sets;
    }

    public int getRepsPerSet() {
        return repsPerSet;
    }

    public void setRepsPerSet(int repsPerSet) {
        this.repsPerSet = repsPerSet;
    }

    public int getTotalReps() {
        return totalReps;
    }

    public void setTotalReps(int totalReps) {
        this.totalReps = totalReps;
    }
}

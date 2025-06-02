package com.example.healthhub.models;

import android.os.Parcel;
import android.os.Parcelable;
import com.google.android.gms.wearable.DataMap;

/**
 * WorkoutDataModel represents the data for a single workout session.
 * It includes details such as the activity type, start/end times, metrics (calories, distance, speed, heart rate),
 * and strength training metrics (sets, reps per set, total reps). This class implements Parcelable so that
 * instances of it can be passed between Android components. It also provides methods to convert its data to/from
 * a DataMap for communication over the Wear Data Layer.
 */
public class WorkoutDataModel implements Parcelable {
    // Fields to store workout information.
    private String activityType;
    private long startTime;
    private long endTime;
    private int squatCount;
    private float calories;
    private float totalDistance;
    private float speed;
    private int heartRate;
    private int sets;
    private int repsPerSet;
    private int totalReps;

    // Default constructor
    public WorkoutDataModel() {
    }

    /**
     * Constructor to initialize all fields of the workout data model.
     *
     * @param activityType  The type of activity performed (e.g., Running, Squats).
     * @param startTime     The starting time of the workout (in milliseconds).
     * @param endTime       The ending time of the workout (in milliseconds).
     * @param squatCount    The number of squats performed.
     * @param calories      The calories burned.
     * @param totalDistance The total distance covered (in meters).
     * @param speed         The average speed (in km/h).
     * @param heartRate     The heart rate during the workout.
     * @param sets          The number of sets performed (for strength training).
     * @param repsPerSet    The number of repetitions per set.
     * @param totalReps     The total number of repetitions performed.
     */
    public WorkoutDataModel(String activityType, long startTime, long endTime, int squatCount, float calories,
                            float totalDistance, float speed, int heartRate, int sets, int repsPerSet, int totalReps) {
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

    /**
     * Constructor used by Parcelable to recreate a WorkoutDataModel from a Parcel.
     *
     * @param in The Parcel containing the workout data.
     */
    protected WorkoutDataModel(Parcel in) {
        activityType = in.readString();
        startTime = in.readLong();
        endTime = in.readLong();
        squatCount = in.readInt();
        calories = in.readFloat();
        totalDistance = in.readFloat();
        speed = in.readFloat();
        heartRate = in.readInt();
        sets = in.readInt();
        repsPerSet = in.readInt();
        totalReps = in.readInt();
    }

    /**
     * Parcelable.Creator implementation for creating instances of WorkoutDataModel from a Parcel.
     */
    public static final Creator<WorkoutDataModel> CREATOR = new Creator<WorkoutDataModel>() {
        @Override
        public WorkoutDataModel createFromParcel(Parcel in) {
            return new WorkoutDataModel(in);
        }

        @Override
        public WorkoutDataModel[] newArray(int size) {
            return new WorkoutDataModel[size];
        }
    };

    // Getters and setters for all fields.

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

    /**
     * Converts the current instance of WorkoutDataModel into a DataMap.
     * A DataMap is useful for sending data via the Wear Data Layer.
     *
     * @return DataMap containing all workout data.
     */
    public DataMap toDataMap() {
        DataMap dataMap = new DataMap();
        dataMap.putString("activityType", activityType);
        dataMap.putLong("startTime", startTime);
        dataMap.putLong("endTime", endTime);
        dataMap.putInt("squatCount", squatCount);
        dataMap.putFloat("calories", calories);
        dataMap.putFloat("totalDistance", totalDistance);
        dataMap.putFloat("speed", speed);
        dataMap.putInt("heartRate", heartRate);
        dataMap.putInt("sets", sets);
        dataMap.putInt("repsPerSet", repsPerSet);
        dataMap.putInt("totalReps", totalReps);
        return dataMap;
    }

    /**
     * Recreates a WorkoutDataModel instance from a DataMap.
     * This is useful for receiving data from the Wear Data Layer.
     *
     * @param dataMap The DataMap containing workout data.
     * @return A new instance of WorkoutDataModel with values populated from the DataMap.
     */
    public static WorkoutDataModel fromDataMap(DataMap dataMap) {
        return new WorkoutDataModel(
                dataMap.getString("activityType"),
                dataMap.getLong("startTime"),
                dataMap.getLong("endTime"),
                dataMap.getInt("squatCount"),
                dataMap.getFloat("calories"),
                dataMap.getFloat("totalDistance"),
                dataMap.getFloat("speed"),
                dataMap.getInt("heartRate"),
                dataMap.getInt("sets"),
                dataMap.getInt("repsPerSet"),
                dataMap.getInt("totalReps")
        );
    }

    @Override
    public int describeContents() {
        // Typically return 0 unless the object has a special file descriptor.
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        // Write all fields to the Parcel in order.
        dest.writeString(activityType);
        dest.writeLong(startTime);
        dest.writeLong(endTime);
        dest.writeInt(squatCount);
        dest.writeFloat(calories);
        dest.writeFloat(totalDistance);
        dest.writeFloat(speed);
        dest.writeInt(heartRate);
        dest.writeInt(sets);
        dest.writeInt(repsPerSet);
        dest.writeInt(totalReps);
    }

    @Override
    public String toString() {
        // Create and return a string representation of the workout data.
        return "WorkoutDataModel{" +
                "activityType='" + activityType + '\'' +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", squatCount=" + squatCount +
                ", calories=" + calories +
                ", totalDistance=" + totalDistance +
                ", speed=" + speed +
                ", heartRate=" + heartRate +
                ", sets=" + sets +
                ", repsPerSet=" + repsPerSet +
                ", totalReps=" + totalReps +
                '}';
    }
}

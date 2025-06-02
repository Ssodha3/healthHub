package com.example.healthhub.models;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.android.gms.wearable.DataMap;

/**
 * WorkoutDataModel encapsulates all the details of a workout session, such as the activity type,
 * start and end times, various performance metrics (calories, distance, speed, heart rate), and
 * strength training details (sets, reps per set, total reps). It implements Parcelable so that
 * instances can be easily passed between Android components. Additionally, it provides methods to
 * convert its state into a DataMap and vice versa, which is particularly useful when communicating
 * data via the Wear Data Layer.
 */
public class WorkoutDataModel implements Parcelable {
    // Workout type (e.g., "Running", "Squats").
    private String activityType;
    // Start time of the workout session in milliseconds.
    private long startTime;
    // End time of the workout session in milliseconds.
    private long endTime;
    // Count of squats performed, if applicable.
    private int squatCount;
    // Total calories burned during the workout.
    private float calories;
    // Total distance covered (in meters).
    private float totalDistance;
    // Average speed during the workout (km/h).
    private float speed;
    // Heart rate recorded during the workout.
    private int heartRate;
    // Number of sets (for strength workouts).
    private int sets;
    // Number of repetitions per set.
    private int repsPerSet;
    // Total number of repetitions performed.
    private int totalReps;

    /**
     * Default constructor.
     */
    public WorkoutDataModel() {
    }

    /**
     * Constructs a WorkoutDataModel with all the specified parameters.
     *
     * @param activityType  The type of the activity (e.g., "Running", "Squats").
     * @param startTime     The start time of the workout (in milliseconds).
     * @param endTime       The end time of the workout (in milliseconds).
     * @param squatCount    The number of squats performed.
     * @param calories      The calories burned.
     * @param totalDistance The total distance covered (in meters).
     * @param speed         The average speed (in km/h).
     * @param heartRate     The heart rate recorded.
     * @param sets          The number of sets (applicable for strength training).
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
     * Constructor that recreates a WorkoutDataModel instance from a Parcel.
     *
     * @param in The Parcel from which to read the workout data.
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
     * The Parcelable.Creator implementation that generates instances of this class from a Parcel.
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

    // ---------------------
    // Getters and Setters
    // ---------------------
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

    // ---------------------------------------------
    // Methods for converting to/from a DataMap
    // ---------------------------------------------

    /**
     * Converts the WorkoutDataModel instance into a DataMap.
     * A DataMap is used in the Wear Data Layer to send data between devices.
     *
     * @return A DataMap with key/value pairs representing the workout data.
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
     * Reconstructs a WorkoutDataModel instance from the given DataMap.
     * This is useful for retrieving workout data sent over the Wear Data Layer.
     *
     * @param dataMap The DataMap containing workout data.
     * @return A new instance of WorkoutDataModel with the data from the map.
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

    // ------------------------------
    // Parcelable interface methods
    // ------------------------------

    @Override
    public int describeContents() {
        // Usually returns 0 unless special objects (like FileDescriptors) are present.
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        // Write out each field into the Parcel in a defined order.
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

    /**
     * Provides a string representation of the WorkoutDataModel for debugging purposes.
     *
     * @return A string summarizing the workout data.
     */
    @Override
    public String toString() {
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

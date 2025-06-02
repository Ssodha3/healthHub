package com.example.healthhub.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.healthhub.models.WorkoutDataEntity;

import java.util.List;

/**
 * WorkoutDataDao is a Data Access Object (DAO) that defines methods for interacting with
 * the "workouts" table in the database. It includes methods to query, insert, update,
 * and delete workout data. Room automatically implements this interface.
 */
@Dao
public interface WorkoutDataDao {

    /**
     * Retrieves a specific workout record by its unique id.
     *
     * @param id The unique id of the workout.
     * @return The WorkoutDataEntity corresponding to the given id.
     */
    @Query("SELECT * FROM workouts WHERE id = :id")
    WorkoutDataEntity getWorkoutById(int id);

    /**
     * Inserts a new workout record into the database.
     *
     * @param workoutData The WorkoutDataEntity object containing workout data to be inserted.
     */
    @Insert
    void insertWorkout(WorkoutDataEntity workoutData);

    /**
     * Updates an existing workout record in the database.
     *
     * @param workoutData The WorkoutDataEntity object with updated workout data.
     */
    @Update
    void updateWorkout(WorkoutDataEntity workoutData);

    /**
     * Deletes a workout record from the database.
     *
     * @param workoutData The WorkoutDataEntity object representing the workout to be deleted.
     */
    @Delete
    void deleteWorkout(WorkoutDataEntity workoutData);

    /**
     * Retrieves all workout records from the database, ordered by the start time in descending order.
     *
     * @return A list of WorkoutDataEntity objects, with the most recent workouts first.
     */
    @Query("SELECT * FROM workouts ORDER BY start_time DESC")
    List<WorkoutDataEntity> getAllWorkouts();
}

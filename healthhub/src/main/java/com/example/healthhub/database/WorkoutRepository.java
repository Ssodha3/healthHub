package com.example.healthhub.database;

import android.content.Context;
import android.util.Log;

import com.example.healthhub.models.WorkoutDataEntity;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * WorkoutRepository acts as an abstraction layer between the data source (Room database)
 * and the rest of the application. It provides asynchronous operations for inserting,
 * updating, deleting, and querying workout data.
 *
 * All database operations are performed on a background thread using an ExecutorService,
 * which prevents blocking the main (UI) thread.
 */

// Also add this interface to WorkoutRepository.java:

public class WorkoutRepository {

    // Reference to the Data Access Object (DAO) for workout data.
    private final WorkoutDataDao workoutDataDao;
    // Executor for running database operations asynchronously.
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    /**
     * Constructor for WorkoutRepository.
     * It initializes the database and obtains the WorkoutDataDao instance.
     *
     * @param context The application context used to build the Room database.
     */
    public WorkoutRepository(Context context) {
        // Get the singleton database instance.
        WorkoutDatabase database = WorkoutDatabase.getDatabase(context);
        // Obtain the DAO from the database.
        workoutDataDao = database.workoutDataDao();
    }

    /**
     * Inserts a new workout record into the database asynchronously.
     *
     * @param workoutData The WorkoutDataEntity object to be inserted.
     */
    public void insert(final WorkoutDataEntity workoutData) {
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                // Insert the workout data via the DAO.
                workoutDataDao.insertWorkout(workoutData);
            }
        });
    }

    /**
     * Updates an existing workout record in the database asynchronously.
     *
     * @param workoutData The WorkoutDataEntity object with updated data.
     */
    public void update(final WorkoutDataEntity workoutData) {
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                // Update the workout record via the DAO.
                workoutDataDao.updateWorkout(workoutData);
            }
        });
    }

    /**
     * Deletes a workout record from the database asynchronously.
     *
     * @param workoutData The WorkoutDataEntity object to be deleted.
     */
    public void delete(final WorkoutDataEntity workoutData) {
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                // Delete the workout record via the DAO.
                workoutDataDao.deleteWorkout(workoutData);
            }
        });
    }

    /**
     * Retrieves all workout records from the database asynchronously.
     * The result is delivered via the provided callback on the calling thread.
     *
     * @param callback A DataCallback to receive the list of WorkoutDataEntity objects.
     */
    public void getAllWorkouts(final DataCallback<List<WorkoutDataEntity>> callback) {
        executorService.execute(() -> {
            // Query all workout records from the DAO.
            List<WorkoutDataEntity> workouts = workoutDataDao.getAllWorkouts();
            // Pass the data back via the callback.
            callback.onDataLoaded(workouts);
        });
    }

    /**
     * Retrieves a single workout record by its ID asynchronously.
     * The result is delivered via the provided callback on the calling thread.
     *
     * @param id The unique ID of the workout.
     * @param callback A DataCallback to receive the WorkoutDataEntity.
     */
    public void getWorkoutById(final int id, final DataCallback<WorkoutDataEntity> callback) {
        executorService.execute(() -> {
            // Query the workout record by ID from the DAO.
            WorkoutDataEntity workout = workoutDataDao.getWorkoutById(id);
            // Return the result via the callback.
            callback.onDataLoaded(workout);
        });
    }

    /**
     * A generic callback interface for asynchronous data operations.
     *
     * @param <T> The type of data being returned.
     */
    public interface DataCallback<T> {
        /**
         * Called when data has been successfully loaded.
         *
         * @param data The data that was loaded.
         */
        void onDataLoaded(T data);
    }

    /**
     * Deletes a workout by its ID asynchronously.
     *
     * @param workoutId The ID of the workout to delete.
     * @param callback A callback to report success or failure.
     */
    public void deleteWorkoutById(final int workoutId, final BooleanCallback callback) {
        executorService.execute(() -> {
            try {
                // First get the workout entity by ID
                WorkoutDataEntity workout = workoutDataDao.getWorkoutById(workoutId);

                if (workout != null) {
                    // Delete the workout
                    workoutDataDao.deleteWorkout(workout);
                    // Return success
                    callback.onResult(true);
                } else {
                    // Workout not found
                    callback.onResult(false);
                }
            } catch (Exception e) {
                // Exception occurred during deletion
                Log.e("WorkoutRepository", "Error deleting workout: " + e.getMessage());
                callback.onResult(false);
            }
        });
    }
}

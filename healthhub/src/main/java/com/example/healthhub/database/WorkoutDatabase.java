package com.example.healthhub.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.healthhub.models.User;
import com.example.healthhub.models.WorkoutDataEntity;

/**
 * WorkoutDatabase is an abstract class extending RoomDatabase, which defines the database configuration
 * and serves as the main access point for the underlying connection to your app's persisted data.
 *
 * It declares the entities (tables) used in the database (WorkoutDataEntity and User) and the associated DAOs.
 * This class also implements a singleton pattern to ensure that only one instance of the database is
 * created throughout the application's lifecycle.
 */
@Database(entities = {WorkoutDataEntity.class, User.class}, version = 2, exportSchema = false)
public abstract class WorkoutDatabase extends RoomDatabase {
    // Abstract method for accessing the WorkoutDataDao; Room generates the actual implementation.
    public abstract WorkoutDataDao workoutDataDao();

    // Abstract method for accessing the UserDao; Room generates the actual implementation.
    public abstract UserDao userDao();

    // A volatile variable to keep the singleton instance of the database.
    private static volatile WorkoutDatabase INSTANCE;

    /**
     * Returns the singleton instance of WorkoutDatabase.
     * If no instance exists, it creates a new one using Room's database builder.
     *
     * @param context the application context used to access the file system.
     * @return the singleton instance of WorkoutDatabase.
     */
    public static WorkoutDatabase getDatabase(final Context context) {
        // Check if the INSTANCE is already initialized.
        if (INSTANCE == null) {
            // Synchronize on the class to prevent concurrent access from multiple threads.
            synchronized (WorkoutDatabase.class) {
                if (INSTANCE == null) {
                    // Build the Room database.
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    WorkoutDatabase.class, "workout_database")
                            // Add migration strategy or fallback to destructive migration
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
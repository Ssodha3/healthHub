package com.example.healthhub.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.healthhub.models.User;

/**
 * Data Access Object for User entities.
 * Provides methods to interact with the users table in the database.
 */
@Dao
public interface UserDao {

    /**
     * Insert a new user into the database.
     * OnConflictStrategy.ABORT will abort the transaction if the email already exists.
     *
     * @param user The User entity to insert
     * @return The new rowId for the inserted item
     */
    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insertUser(User user);

    /**
     * Update an existing user in the database.
     *
     * @param user The User entity with updated data
     */
    @Update
    void updateUser(User user);

    /**
     * Find a user by email.
     *
     * @param email The email to search for
     * @return The User entity if found, null otherwise
     */
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    User findUserByEmail(String email);

    /**
     * Get a user by ID.
     *
     * @param userId The user ID to search for
     * @return The User entity if found, null otherwise
     */
    @Query("SELECT * FROM users WHERE id = :userId")
    User getUserById(int userId);

    /**
     * Check if a user exists with the given email and password.
     * Used for login validation.
     *
     * @param email The email to check
     * @param password The password to check (should be hashed)
     * @return The User if credentials are valid, null otherwise
     */
    @Query("SELECT * FROM users WHERE email = :email AND password = :password LIMIT 1")
    User validateUser(String email, String password);

    /**
     * Count the number of users with the given email.
     * Used to check if an email is already registered.
     *
     * @param email The email to check
     * @return The count of users with the given email (0 or 1)
     */
    @Query("SELECT COUNT(*) FROM users WHERE email = :email")
    int countUsersByEmail(String email);
}
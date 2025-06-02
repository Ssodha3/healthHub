package com.example.healthhub.auth;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.example.healthhub.database.WorkoutDatabase;
import com.example.healthhub.models.User;
import com.example.healthhub.utils.PasswordUtils;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * AuthManager handles user authentication, registration, and session management.
 * It provides methods for login, registration, and session validation.
 */
public class AuthManager {
    private static final String TAG = "AuthManager";
    private static final String PREF_NAME = "auth_prefs";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";

    private final Context context;
    private final WorkoutDatabase database;
    private final Executor executor;
    private final Handler mainHandler;
    private final SharedPreferences prefs;

    /**
     * Constructor for AuthManager.
     *
     * @param context Application context for database and SharedPreferences access
     */
    public AuthManager(Context context) {
        this.context = context.getApplicationContext();
        this.database = WorkoutDatabase.getDatabase(context);
        this.executor = Executors.newSingleThreadExecutor();
        this.mainHandler = new Handler(Looper.getMainLooper());
        this.prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    /**
     * Interface for authentication callbacks.
     */
    public interface AuthCallback {
        void onSuccess();
        void onError(String errorMessage);
    }

    /**
     * Register a new user.
     *
     * @param email User's email
     * @param password User's password (will be hashed)
     * @param name User's display name
     * @param callback Callback for registration result
     */
    public void registerUser(String email, String password, String name, AuthCallback callback) {
        executor.execute(() -> {
            try {
                // Check if email already exists
                if (database.userDao().countUsersByEmail(email) > 0) {
                    // Post to main thread
                    mainHandler.post(() -> callback.onError("Email already registered"));
                    return;
                }

                // Hash password for security
                String hashedPassword = PasswordUtils.hashPassword(password);

                // Create and insert user
                User newUser = new User(email, hashedPassword, name);
                long userId = database.userDao().insertUser(newUser);

                if (userId > 0) {
                    // Post to main thread
                    mainHandler.post(() -> callback.onSuccess());
                } else {
                    // Post to main thread
                    mainHandler.post(() -> callback.onError("Registration failed"));
                }
            } catch (Exception e) {
                Log.e(TAG, "Error registering user", e);
                final String errorMsg = "Registration error: " + e.getMessage();
                // Post to main thread
                mainHandler.post(() -> callback.onError(errorMsg));
            }
        });
    }

    /**
     * Log in a user.
     *
     * @param email User's email
     * @param password User's password
     * @param callback Callback for login result
     */
    public void loginUser(String email, String password, AuthCallback callback) {
        executor.execute(() -> {
            try {
                // Find user by email
                User user = database.userDao().findUserByEmail(email);

                if (user == null) {
                    // Post to main thread
                    mainHandler.post(() -> callback.onError("User not found"));
                    return;
                }

                // Verify password
                if (PasswordUtils.verifyPassword(password, user.getPassword())) {
                    // Update last login time
                    user.updateLoginTime();
                    database.userDao().updateUser(user);

                    // Save session data
                    saveUserSession(user);

                    // Post to main thread
                    mainHandler.post(() -> callback.onSuccess());
                } else {
                    // Post to main thread
                    mainHandler.post(() -> callback.onError("Invalid password"));
                }
            } catch (Exception e) {
                Log.e(TAG, "Error logging in", e);
                final String errorMsg = "Login error: " + e.getMessage();
                // Post to main thread
                mainHandler.post(() -> callback.onError(errorMsg));
            }
        });
    }

    /**
     * Save user session data to SharedPreferences.
     *
     * @param user The logged-in user
     */
    private void saveUserSession(User user) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt(KEY_USER_ID, user.getId());
        editor.putString(KEY_USER_EMAIL, user.getEmail());
        editor.putString(KEY_USER_NAME, user.getName());
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.apply();
    }

    /**
     * Check if a user is currently logged in.
     *
     * @return true if logged in, false otherwise
     */
    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    /**
     * Get the current user ID.
     *
     * @return The user ID or -1 if not logged in
     */
    public int getCurrentUserId() {
        return prefs.getInt(KEY_USER_ID, -1);
    }

    /**
     * Get the current user's name.
     *
     * @return The user's name or empty string if not logged in
     */
    public String getCurrentUserName() {
        return prefs.getString(KEY_USER_NAME, "");
    }

    /**
     * Get the current user's email.
     *
     * @return The user's email or empty string if not logged in
     */
    public String getCurrentUserEmail() {
        return prefs.getString(KEY_USER_EMAIL, "");
    }

    /**
     * Log out the current user.
     */
    public void logout() {
        SharedPreferences.Editor editor = prefs.edit();
        editor.remove(KEY_USER_ID);
        editor.remove(KEY_USER_EMAIL);
        editor.remove(KEY_USER_NAME);
        editor.putBoolean(KEY_IS_LOGGED_IN, false);
        editor.apply();
    }

    /**
     * Get the current user from the database.
     *
     * @param callback Callback with the User object or error
     */
    public void getCurrentUser(UserCallback callback) {
        if (!isLoggedIn()) {
            callback.onError("No user logged in");
            return;
        }

        int userId = getCurrentUserId();
        executor.execute(() -> {
            try {
                User user = database.userDao().getUserById(userId);
                if (user != null) {
                    // Post to main thread
                    mainHandler.post(() -> callback.onUserLoaded(user));
                } else {
                    // Post to main thread
                    mainHandler.post(() -> callback.onError("User not found"));
                }
            } catch (Exception e) {
                Log.e(TAG, "Error getting current user", e);
                final String errorMsg = "Error: " + e.getMessage();
                // Post to main thread
                mainHandler.post(() -> callback.onError(errorMsg));
            }
        });
    }

    /**
     * Interface for user callbacks.
     */
    public interface UserCallback {
        void onUserLoaded(User user);
        void onError(String errorMessage);
    }
}
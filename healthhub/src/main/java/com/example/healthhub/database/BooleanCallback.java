package com.example.healthhub.database;

/**
 * A callback interface for boolean operations.
 */
public interface BooleanCallback {
    /**
     * Called when operation is complete.
     *
     * @param success True if the operation was successful; false otherwise.
     */
    void onResult(boolean success);
}

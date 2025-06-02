package com.example.healthhub.utils;

import android.content.Context;
import android.util.Log;

import com.example.healthhub.models.WorkoutDataModel;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.wearable.DataClient;
import com.google.android.gms.wearable.PutDataMapRequest;
import com.google.android.gms.wearable.PutDataRequest;
import com.google.android.gms.wearable.Wearable;

/**
 * WearDataSender provides a method to send workout data (represented by a WorkoutDataModel)
 * to a companion device using the Wearable Data Layer. It converts the model into a DataMap,
 * attaches a timestamp for uniqueness, and sends it using a DataClient.
 */
public class WearDataSender {
    // Tag for logging.
    private static final String TAG = "WearDataSender";
    // Path to which the data item will be sent.
    private static final String WORKOUT_DATA_PATH = "/workout_data";

    // DataClient instance used to send data via the Wearable API.
    private DataClient dataClient;

    /**
     * Constructor for WearDataSender.
     *
     * @param context The application context used to initialize the DataClient.
     */
    public WearDataSender(Context context) {
        // Get the DataClient instance from the Wearable API.
        dataClient = Wearable.getDataClient(context);
    }

    /**
     * Sends the given workout data to a companion device using the Wear Data Layer.
     * It creates a DataMap request, adds all key/value pairs from the workout data,
     * appends a timestamp for uniqueness, and then sends the data item.
     *
     * @param workoutData The WorkoutDataModel instance containing workout details.
     */
    public void sendWorkoutData(WorkoutDataModel workoutData) {
        // Create a PutDataMapRequest for the specified path.
        PutDataMapRequest putDataMapRequest = PutDataMapRequest.create(WORKOUT_DATA_PATH);
        // Convert the workoutData model into a DataMap and add all key/value pairs.
        putDataMapRequest.getDataMap().putAll(workoutData.toDataMap());
        // Add a timestamp to the DataMap to ensure uniqueness of each data item.
        putDataMapRequest.getDataMap().putLong("timestamp", System.currentTimeMillis());

        // Convert the DataMapRequest into a PutDataRequest.
        PutDataRequest request = putDataMapRequest.asPutDataRequest();
        // Mark the request as urgent to send it immediately.
        request.setUrgent();

        // Use the DataClient to send the data item asynchronously.
        dataClient.putDataItem(request)
                // Success listener: log that the data item was sent successfully.
                .addOnSuccessListener(new OnSuccessListener<Object>() {
                    @Override
                    public void onSuccess(Object dataItem) {
                        Log.d(TAG, "Workout data sent successfully: " + dataItem);
                    }
                })
                // Failure listener: log the error if the data item failed to send.
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(Exception e) {
                        Log.e(TAG, "Failed to send workout data", e);
                    }
                });
    }
}

package com.example.healthhub.notifications;

import android.content.Context;
import android.util.Log;

import com.example.healthhub.models.WorkoutDataModel;
import com.example.healthhub.models.WorkoutDataEntity;
import com.example.healthhub.database.WorkoutRepository;
import com.google.android.gms.wearable.DataClient;
import com.google.android.gms.wearable.DataEvent;
import com.google.android.gms.wearable.DataEventBuffer;
import com.google.android.gms.wearable.DataMap;
import com.google.android.gms.wearable.DataMapItem;
import com.google.android.gms.wearable.Wearable;

/**
 * CompanionDataReceiver listens for changes in the Wearable Data Layer.
 * When workout data is received on the specified path, it converts the data into a
 * WorkoutDataModel, logs the data, converts it into a WorkoutDataEntity, and saves
 * the workout information into the local database.
 */
public class CompanionDataReceiver implements DataClient.OnDataChangedListener {
    private static final String TAG = "CompanionDataReceiver";
    // Define the data path expected from the companion device.
    private static final String WORKOUT_DATA_PATH = "/workout_data";

    private Context context;
    // Repository instance to store received workout data.
    private WorkoutRepository repository;

    /**
     * Constructor for CompanionDataReceiver.
     *
     * @param context The application context used for registering the data listener and database operations.
     */
    public CompanionDataReceiver(Context context) {
        this.context = context;
        // Initialize the repository to allow database operations.
        this.repository = new WorkoutRepository(context);
    }

    /**
     * Registers this receiver as a listener for incoming data events on the Wearable Data Layer.
     */
    public void register() {
        Wearable.getDataClient(context).addListener(this);
    }

    /**
     * Unregisters this receiver so that it stops listening for data events.
     */
    public void unregister() {
        Wearable.getDataClient(context).removeListener(this);
    }

    /**
     * Callback invoked when data changes on the Wearable Data Layer.
     * The receiver iterates through all data events, and if the event type indicates a change
     * and the data item's path matches the expected workout data path, it processes the data.
     *
     * @param dataEvents A buffer containing the incoming data events.
     */
    @Override
    public void onDataChanged(DataEventBuffer dataEvents) {
        // Iterate over each data event.
        for (DataEvent event : dataEvents) {
            // Check that the event is a change type and the data path matches.
            if (event.getType() == DataEvent.TYPE_CHANGED &&
                    event.getDataItem().getUri().getPath().equals(WORKOUT_DATA_PATH)) {

                // Extract the DataMap from the data item.
                DataMap dataMap = DataMapItem.fromDataItem(event.getDataItem()).getDataMap();
                // Convert the DataMap into a WorkoutDataModel.
                WorkoutDataModel workoutData = WorkoutDataModel.fromDataMap(dataMap);

                // Log the received workout data for debugging purposes.
                Log.d(TAG, "Received workout data: " + workoutData.toString());

                // Convert the WorkoutDataModel into a WorkoutDataEntity for saving into the database.
                WorkoutDataEntity entity = convertToEntity(workoutData);
                // Insert the entity asynchronously into the local Room database.
                repository.insert(entity);
                Log.d(TAG, "Workout data saved to database");
            }
        }
    }

    /**
     * Helper method that converts a WorkoutDataModel object into a WorkoutDataEntity.
     * This is necessary since the model used for sending data over the Wear Data Layer might be different
     * from the entity used for local database storage.
     *
     * @param model The WorkoutDataModel to convert.
     * @return A new WorkoutDataEntity populated with the data from the model.
     */
    private WorkoutDataEntity convertToEntity(WorkoutDataModel model) {
        return new WorkoutDataEntity(
                model.getActivityType(),
                model.getStartTime(),
                model.getEndTime(),
                model.getSquatCount(),
                model.getCalories(),
                model.getTotalDistance(),
                model.getSpeed(),
                model.getHeartRate(),
                model.getSets(),
                model.getRepsPerSet(),
                model.getTotalReps()
        );
    }
}

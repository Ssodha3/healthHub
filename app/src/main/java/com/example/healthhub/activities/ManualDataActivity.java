package com.example.healthhub.activities;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.Vibrator;
import android.util.Log;
import android.view.View;
import android.widget.NumberPicker;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintLayout.LayoutParams;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.healthhub.R;
import com.example.healthhub.databinding.ActivityManualDataBinding;
import com.example.healthhub.models.WorkoutDataModel;
import com.example.healthhub.utils.WearDataSender;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * ManualDataActivity allows the user to manually enter data for strength exercises,
 * such as push-ups, pull-ups, or squats (when manual recording is preferred).
 * It displays number pickers for sets and reps, shows a running total of reps,
 * monitors the heart rate via a sensor, saves the workout locally, and sends the data
 * to a companion device via WearDataSender.
 *
 * This version uses view binding to access UI elements and includes extensive inline explanations.
 */
public class ManualDataActivity extends AppCompatActivity implements SensorEventListener {

    private static final String TAG = "ManualDataActivity";
    private static final int PERMISSION_REQUEST_BODY_SENSORS = 1002;

    // View binding reference for activity_manual_data.xml.
    private ActivityManualDataBinding binding;

    // Programmatically created TextView to display the heart rate.
    private TextView heartRateText;

    // Data fields.
    private String exerciseType;
    private long startTime;
    private int heartRate = 0;
    private WearDataSender wearDataSender;

    // Sensor objects for heart rate monitoring.
    private SensorManager sensorManager;
    private Sensor heartRateSensor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Inflate the layout using view binding.
        binding = ActivityManualDataBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Retrieve the exercise type from the intent extras.
        exerciseType = getIntent().getStringExtra("type");
        if (exerciseType == null) {
            exerciseType = "Exercise";
        }

        // Record the start time of the workout session.
        startTime = System.currentTimeMillis();

        // Initialize the WearDataSender to send workout data to the companion device.
        wearDataSender = new WearDataSender(this);

        // Set up the heart rate sensor (will request permission if needed).
        setupHeartRateSensor();

        // Initialize UI components using view binding.
        initializeUI();

        // Set up listeners for the number pickers and buttons.
        setupListeners();
    }

    /**
     * Checks for BODY_SENSORS permission and sets up the heart rate sensor.
     * If the permission is not granted, it requests the permission.
     */
    private void setupHeartRateSensor() {
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.BODY_SENSORS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{android.Manifest.permission.BODY_SENSORS},
                    PERMISSION_REQUEST_BODY_SENSORS);
        } else {
            initializeHeartRateSensor();
        }
    }

    /**
     * Initializes the heart rate sensor by retrieving it from the SensorManager.
     */
    private void initializeHeartRateSensor() {
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            heartRateSensor = sensorManager.getDefaultSensor(Sensor.TYPE_HEART_RATE);
            if (heartRateSensor == null) {
                Log.w(TAG, "No heart rate sensor found on this device");
            }
        }
    }

    /**
     * Initializes UI components by binding view references and making
     * necessary programmatic adjustments.
     */
    private void initializeUI() {
        // Set the exercise type title.
        binding.exerciseTypeText.setText(exerciseType);

        // Configure number pickers.
        binding.setsPicker.setMinValue(1);
        binding.setsPicker.setMaxValue(10);
        binding.setsPicker.setValue(3);

        binding.repsPicker.setMinValue(1);
        binding.repsPicker.setMaxValue(50);
        binding.repsPicker.setValue(10);

        // Update the initial total reps display.
        updateTotalReps();

        // Programmatically create the heart rate TextView.
        heartRateText = new TextView(this);
        heartRateText.setId(View.generateViewId());
        heartRateText.setText(R.string.measuring_heart_rate);
        // Set text properties (color, size).
        heartRateText.setTextColor(getResources().getColor(android.R.color.white));
        heartRateText.setTextSize(16);

        // Get the main ConstraintLayout from the binding (assumes the root layout has id "main").
        ConstraintLayout layout = binding.main;
        // Create layout parameters for the heart rate TextView.
        LayoutParams params = new LayoutParams(
                LayoutParams.WRAP_CONTENT,
                LayoutParams.WRAP_CONTENT);
        // Position the heart rate TextView below the total reps TextView.
        params.topToBottom = binding.totalRepsText.getId();
        params.startToStart = LayoutParams.PARENT_ID;
        params.endToEnd = LayoutParams.PARENT_ID;
        params.topMargin = 16;
        // Add the heart rate TextView to the main layout.
        layout.addView(heartRateText, params);

        // Adjust the save button's layout to be positioned below the heart rate TextView.
        LayoutParams saveParams = (LayoutParams) binding.saveButton.getLayoutParams();
        saveParams.topToBottom = heartRateText.getId();
        binding.saveButton.setLayoutParams(saveParams);
    }

    /**
     * Sets up listeners for number pickers to update total reps
     * and for the save and cancel buttons.
     */
    private void setupListeners() {
        // Listener to update total reps when either sets or reps pickers change.
        NumberPicker.OnValueChangeListener valueChangeListener = (picker, oldVal, newVal) -> updateTotalReps();
        binding.setsPicker.setOnValueChangedListener(valueChangeListener);
        binding.repsPicker.setOnValueChangedListener(valueChangeListener);

        // Listener for the save button to save the workout data.
        binding.saveButton.setOnClickListener(v -> saveWorkout());
        // Listener for the cancel button to exit without saving.
        binding.cancelButton.setOnClickListener(v -> finish());
    }

    /**
     * Calculates the total number of reps and updates the corresponding TextView.
     */
    private void updateTotalReps() {
        int totalReps = binding.setsPicker.getValue() * binding.repsPicker.getValue();
        binding.totalRepsText.setText(String.format(Locale.getDefault(), "Total: %d reps", totalReps));
    }

    /**
     * Collects the entered workout data, saves it locally, sends the data
     * to the companion device, provides haptic feedback, and finishes the activity.
     */
    private void saveWorkout() {
        int sets = binding.setsPicker.getValue();
        int repsPerSet = binding.repsPicker.getValue();
        int totalReps = sets * repsPerSet;
        long endTime = System.currentTimeMillis();

        // Create a workout session data object.
        WorkoutSession session = new WorkoutSession(
                exerciseType,
                startTime,
                endTime,
                sets,
                repsPerSet,
                totalReps,
                heartRate);

        // Save the workout locally in SharedPreferences.
        saveWorkoutLocally(session);

        // Prepare a workout data model to send to the companion device.
        WorkoutDataModel workoutData = new WorkoutDataModel(
                exerciseType,    // activityType
                startTime,       // startTime
                endTime,         // endTime
                0,               // squatCount (not applicable)
                0,               // calories (not tracked for strength exercises)
                0,               // totalDistance (not applicable)
                0,               // speed (not applicable)
                heartRate,       // heartRate
                sets,            // sets
                repsPerSet,      // repsPerSet
                totalReps        // totalReps
        );

        // Send the workout data to the companion device.
        wearDataSender.sendWorkoutData(workoutData);
        Log.d(TAG, "Sending workout data to companion device");

        // Provide haptic feedback upon saving.
        Vibrator vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        if (vibrator != null) {
            vibrator.vibrate(100);
        }

        // Show a confirmation message to the user.
        String message = String.format(Locale.getDefault(),
                "Saved %d %s (%d sets of %d) HR: %d bpm",
                totalReps, exerciseType, sets, repsPerSet, heartRate);
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();

        // Finish the activity.
        finish();
    }

    /**
     * Saves the workout summary locally using SharedPreferences.
     *
     * @param session The WorkoutSession object containing the workout data.
     */
    private void saveWorkoutLocally(WorkoutSession session) {
        try {
            // Format the workout summary string.
            String workoutSummary = String.format(Locale.getDefault(),
                    "Exercise: %s\nSets: %d\nReps per set: %d\nTotal reps: %d\nHeart rate: %d bpm\nDate: %s",
                    session.exerciseType,
                    session.sets,
                    session.repsPerSet,
                    session.totalReps,
                    session.heartRate,
                    new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date(session.startTime))
            );

            // Save the summary in SharedPreferences.
            SharedPreferences prefs = getSharedPreferences("WorkoutHistory", MODE_PRIVATE);
            String key = "workout_" + System.currentTimeMillis();
            prefs.edit().putString(key, workoutSummary).apply();

            Log.i(TAG, "Workout saved locally: " + workoutSummary);
        } catch (Exception e) {
            Log.e(TAG, "Failed to save workout locally", e);
            Toast.makeText(this, "Error saving workout data", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Register the heart rate sensor listener if available.
        if (heartRateSensor != null) {
            sensorManager.registerListener(this, heartRateSensor, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Unregister the sensor listener when the activity is paused.
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    /**
     * Called when a sensor value changes. In this case, updates the heart rate display.
     */
    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_HEART_RATE) {
            heartRate = (int) event.values[0];
            // Update the dynamically-added heart rate TextView.
            heartRateText.setText(String.format(Locale.getDefault(), "Heart Rate: %d BPM", heartRate));
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Not used in this implementation.
    }

    /**
     * Handles the result of the BODY_SENSORS permission request.
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_BODY_SENSORS) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // If permission is granted, initialize the heart rate sensor.
                initializeHeartRateSensor();
            } else {
                Toast.makeText(this, "Body sensors permission required for heart rate monitoring", Toast.LENGTH_SHORT).show();
            }
        }
    }

    /**
     * A simple data class representing a workout session.
     */
    private static class WorkoutSession {
        final String exerciseType;
        final long startTime;
        final long endTime;
        final int sets;
        final int repsPerSet;
        final int totalReps;
        final int heartRate;

        WorkoutSession(String exerciseType, long startTime, long endTime,
                       int sets, int repsPerSet, int totalReps, int heartRate) {
            this.exerciseType = exerciseType;
            this.startTime = startTime;
            this.endTime = endTime;
            this.sets = sets;
            this.repsPerSet = repsPerSet;
            this.totalReps = totalReps;
            this.heartRate = heartRate;
        }
    }
}

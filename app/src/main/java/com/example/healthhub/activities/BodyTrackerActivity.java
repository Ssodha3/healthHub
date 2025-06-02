package com.example.healthhub.activities;

import android.app.Activity;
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
import android.view.WindowManager;
import android.widget.Toast;

import com.example.healthhub.databinding.ActivityBodyTrackerBinding;
import com.example.healthhub.models.WorkoutDataModel;
import com.example.healthhub.utils.WearDataSender;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Timer;
import java.util.TimerTask;

public class BodyTrackerActivity extends Activity implements SensorEventListener {

    // Tag for logging
    private static final String TAG = "BodyTrackerActivity";

    // View binding instance for activity_body_tracker.xml
    private ActivityBodyTrackerBinding binding;

    // Sensor and sensor manager variables
    private SensorManager sensorManager;
    private Sensor accelerometer;
    private Sensor heartRateSensor;
    private Vibrator vibrator;

    // Workout tracking variables
    private int squatCount = 0;
    private boolean inSquat = false;
    private long lastSquatTime = 0;
    private static final long SQUAT_COOLDOWN = 1000; // 1 second cooldown between squats
    private static final float SQUAT_DOWN_THRESHOLD = -2.0f; // Threshold when user goes down in a squat
    private static final float SQUAT_UP_THRESHOLD = 2.0f;    // Threshold when user comes up from a squat

    // Permission request constant
    private static final int REQUEST_BODY_SENSORS = 3;

    // Utility classes for data sending and workout data handling
    private WearDataSender wearDataSender;

    // Timer variables for the workout duration
    private Timer workoutTimer;
    private int secondsElapsed = 0;

    // Calories calculation constants
    private float caloriesBurned = 0;
    private static final float CALORIES_PER_SQUAT = 0.32f; // Approximate calories burned per squat

    // Heart rate variable
    private int currentHeartRate = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Inflate the layout using view binding
        binding = ActivityBodyTrackerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Keep the screen on during the workout session
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        // Initialize the WearDataSender for communicating with the companion device
        wearDataSender = new WearDataSender(this);

        // Initialize sensor manager and sensors (accelerometer for squats, and heart rate sensor)
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);

        // Initialize heart rate sensor and request necessary permissions
        initializeHeartRateSensor();
        requestBodySensorsPermission();

        // Set up the finish workout button click listener using view binding
        binding.finishButton.setOnClickListener(v -> finishWorkout());

        // Start the workout timer that tracks duration
        startWorkoutTimer();

        // Initialize UI with current workout status
        updateUI();
    }

    /**
     * Starts a timer that updates the workout duration every second.
     */
    private void startWorkoutTimer() {
        workoutTimer = new Timer();
        workoutTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                secondsElapsed++;
                runOnUiThread(() -> updateTimerDisplay());
            }
        }, 0, 1000); // Schedule to run every 1 second.
    }

    /**
     * Updates the timer TextView to display the elapsed workout duration.
     */
    private void updateTimerDisplay() {
        int hours = secondsElapsed / 3600;
        int minutes = (secondsElapsed % 3600) / 60;
        int seconds = secondsElapsed % 60;
        binding.timerText.setText(String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds));
    }

    /**
     * Updates the UI elements for squat count, calories burned, and status.
     */
    private void updateUI() {
        binding.squatCountText.setText(String.valueOf(squatCount));
        binding.caloriesText.setText(String.format(Locale.getDefault(), "%.1f cal", caloriesBurned));
        binding.statusText.setText(inSquat ? "DOWN" : "READY");
    }

    /**
     * Increments the squat counter, calculates the calories burned,
     * provides haptic feedback, and updates the UI.
     */
    private void countSquat() {
        squatCount++;
        caloriesBurned = squatCount * CALORIES_PER_SQUAT;
        // Provide a short vibration as haptic feedback
        vibrator.vibrate(100);
        updateUI();
    }

    /**
     * Completes the workout by compiling the summary, saving the workout locally,
     * sending the data to the companion device, and finishing the activity.
     */
    private void finishWorkout() {
        // Calculate workout start time based on the elapsed duration.
        long startTime = System.currentTimeMillis() - (secondsElapsed * 1000);
        long endTime = System.currentTimeMillis();

        // Create a summary string with workout details.
        String summary = String.format(Locale.getDefault(),
                "Workout: %s\nSquats: %d\nDuration: %s\nCalories: %.1f",
                new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date()),
                squatCount,
                binding.timerText.getText(),
                caloriesBurned);

        // Save the workout data locally using SharedPreferences.
        saveWorkoutLocally(summary);

        // Create a WorkoutDataModel object to encapsulate workout details.
        WorkoutDataModel workoutData = new WorkoutDataModel(
                "Squats",           // Activity type.
                startTime,          // Start time.
                endTime,            // End time.
                squatCount,         // Number of squats.
                caloriesBurned,     // Calories burned.
                0,                  // Total distance (not applicable for squats).
                0,                  // Speed (not applicable for squats).
                currentHeartRate,   // Heart rate.
                1,                  // Number of sets (defaulted to 1).
                squatCount,         // Reps per set (all squats in one set).
                squatCount          // Total repetitions.
        );

        // Send the workout data to the companion device.
        wearDataSender.sendWorkoutData(workoutData);
        Log.d(TAG, "Sending workout data to companion device");

        // Show a toast to the user as a summary of the workout.
        Toast.makeText(this, "Workout completed: " + squatCount + " squats", Toast.LENGTH_SHORT).show();

        // Finish the activity.
        finish();
    }

    /**
     * Saves the workout summary locally using SharedPreferences.
     *
     * @param summary The summary string containing workout details.
     */
    private void saveWorkoutLocally(String summary) {
        try {
            SharedPreferences prefs = getSharedPreferences("WorkoutHistory", MODE_PRIVATE);
            String key = "workout_" + System.currentTimeMillis();
            prefs.edit().putString(key, summary).apply();
            Log.i(TAG, "Workout saved locally: " + summary);
        } catch (Exception e) {
            Log.e(TAG, "Failed to save workout locally", e);
        }
    }

    /**
     * Initializes the heart rate sensor, and alerts the user if it's unavailable.
     */
    private void initializeHeartRateSensor() {
        heartRateSensor = sensorManager.getDefaultSensor(Sensor.TYPE_HEART_RATE);
        if (heartRateSensor == null) {
            Log.w(TAG, "No heart rate sensor found on this device");
            binding.heartRateText.setText("No HR sensor");
            Toast.makeText(this, "No heart rate sensor available on this device", Toast.LENGTH_LONG).show();
        } else {
            Log.i(TAG, "Heart rate sensor found");
        }
    }

    /**
     * Checks and requests the BODY_SENSORS permission if it has not already been granted.
     */
    private void requestBodySensorsPermission() {
        if (checkSelfPermission(android.Manifest.permission.BODY_SENSORS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.BODY_SENSORS}, REQUEST_BODY_SENSORS);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Register sensor listeners for both accelerometer and heart rate sensor.
        sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME);
        if (heartRateSensor != null) {
            sensorManager.registerListener(this, heartRateSensor, SensorManager.SENSOR_DELAY_NORMAL);
            Log.d(TAG, "Heart rate sensor registered");
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Unregister sensor listeners and cancel the workout timer when the activity is paused.
        sensorManager.unregisterListener(this);
        if (workoutTimer != null) {
            workoutTimer.cancel();
        }
    }

    /**
     * Handles sensor updates for both accelerometer and heart rate sensor.
     *
     * @param event The sensor event data.
     */
    @Override
    public void onSensorChanged(SensorEvent event) {
        // Handle accelerometer events to count squats
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            float z = event.values[2]; // Z-axis (vertical acceleration).
            long currentTime = System.currentTimeMillis();

            // Check if user is starting a squat (moving downward)
            if (!inSquat && z < SQUAT_DOWN_THRESHOLD) {
                inSquat = true;
                binding.statusText.setText("DOWN");
            }
            // Check if user has finished the squat (moving upward)
            else if (inSquat && z > SQUAT_UP_THRESHOLD) {
                if (currentTime - lastSquatTime > SQUAT_COOLDOWN) {
                    countSquat();
                    lastSquatTime = currentTime;
                }
                inSquat = false;
                binding.statusText.setText("READY");
            }
        }
        // Handle heart rate sensor events
        else if (event.sensor.getType() == Sensor.TYPE_HEART_RATE) {
            if (event.values.length > 0) {
                float heartRate = event.values[0];
                currentHeartRate = Math.round(heartRate);
                runOnUiThread(() -> {
                    binding.heartRateText.setText(String.format(Locale.getDefault(), "%d bpm", currentHeartRate));
                });
                Log.d(TAG, "Heart rate: " + currentHeartRate);
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // No action is required for accuracy changes in this implementation.
    }

    /**
     * Handles the result of permission requests.
     *
     * @param requestCode  The request code passed.
     * @param permissions  The requested permissions.
     * @param grantResults The result for the corresponding permissions.
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        if (requestCode == REQUEST_BODY_SENSORS) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Log.i(TAG, "Body sensors permission granted");
            } else {
                Log.w(TAG, "Body sensors permission denied");
                Toast.makeText(this, "Heart rate monitoring disabled", Toast.LENGTH_SHORT).show();
            }
        }
    }
}

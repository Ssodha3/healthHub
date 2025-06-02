package com.example.healthhub.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.wear.widget.WearableLinearLayoutManager;
import androidx.wear.widget.WearableRecyclerView;

import com.example.healthhub.R;
import com.example.healthhub.adapters.WorkoutAdapter;
import com.example.healthhub.databinding.ActivityMainBinding;
import com.example.healthhub.fragments.ReminderDialogFragment;
import com.example.healthhub.fragments.SnoozeSettingsDialogFragment;
import com.example.healthhub.utils.NotificationHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * MainActivity serves as the launcher screen for the Health Hub application.
 * It displays a list of available workout types using a WearableRecyclerView,
 * handles notification permission requests, and launches the appropriate activity
 * when a workout is selected.
 *
 * This version uses view binding to access layout elements and includes detailed comments.
 */
public class MainActivity extends AppCompatActivity implements WorkoutAdapter.OnWorkoutClickListener {

    // View binding instance for activity_main.xml.
    private ActivityMainBinding binding;

    // WearableRecyclerView that displays the list of workouts.
    private WearableRecyclerView recyclerView;

    // Notification permission request code for Android 13+ (not used directly, but kept for reference).
    private static final int NOTIFICATION_PERMISSION_CODE = 100;

    // ActivityResultLauncher to request the POST_NOTIFICATIONS permission on Android 13+.
    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    // Permission granted; proceed with showing the reminder dialog.
                    showReminderDialog();
                } else {
                    // Permission denied; inform the user that reminders will not work.
                    Toast.makeText(this, "Notification permission denied. Reminders won't work.", Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Initialize view binding by inflating the layout.
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Obtain the WearableRecyclerView instance via view binding.
        recyclerView = binding.workoutList;
        // Enable centering of edge items on Wear OS.
        recyclerView.setEdgeItemsCenteringEnabled(true);
        recyclerView.setLayoutManager(new WearableLinearLayoutManager(this));

        // Build a list of workout items (each includes a title, icon, and type).
        List<WorkoutAdapter.WorkoutItem> workoutItems = new ArrayList<>();
        workoutItems.add(new WorkoutAdapter.WorkoutItem("Running", R.drawable.ic_running, WorkoutAdapter.WorkoutType.RUNNING));
        workoutItems.add(new WorkoutAdapter.WorkoutItem("Walking", R.drawable.ic_walking, WorkoutAdapter.WorkoutType.WALKING));
        workoutItems.add(new WorkoutAdapter.WorkoutItem("Cycling", R.drawable.ic_cycling, WorkoutAdapter.WorkoutType.CYCLING));
        workoutItems.add(new WorkoutAdapter.WorkoutItem("Squats", R.drawable.ic_squats, WorkoutAdapter.WorkoutType.SQUATS));
        workoutItems.add(new WorkoutAdapter.WorkoutItem("Push-ups", R.drawable.ic_pushups, WorkoutAdapter.WorkoutType.PUSHUPS));
        workoutItems.add(new WorkoutAdapter.WorkoutItem("Pull-ups", R.drawable.ic_pullups, WorkoutAdapter.WorkoutType.PULLUPS));

        // Create an adapter with the list of workout items and set it to the recycler view.
        WorkoutAdapter adapter = new WorkoutAdapter(this, workoutItems, this);
        recyclerView.setAdapter(adapter);

        // Set up notification reminder functionality.
        setupNotificationReminder();

        // Set an OnClickListener on the notification action button using view binding.
        binding.actionNotification.setOnClickListener(v -> checkNotificationPermission());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the options menu defined in res/menu/main_menu.xml.
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        // Handle menu item selections.
        if (item.getItemId() == R.id.menu_reminders) {
            // If the reminder menu option is selected, display the reminder dialog.
            showReminderDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Prepares the notification reminder by creating the notification channel and checking
     * if a reminder is already set. If no reminder is set, it will check for notification permission.
     */
    private void setupNotificationReminder() {
        // Create the notification channel (required for Android 8.0+).
        NotificationHelper.createNotificationChannel(this);

        // If no reminder is currently set, check for notification permission.
        if (!NotificationHelper.isReminderSet(this)) {
            checkNotificationPermission();
        }
    }

    /**
     * Checks for the POST_NOTIFICATIONS permission on Android 13+,
     * otherwise, shows the reminder dialog directly.
     */
    private void checkNotificationPermission() {
        // For Android 13 (TIRAMISU) or newer, runtime permission is required.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                // Launch permission request if not already granted.
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            } else {
                // Permission has already been granted; show the reminder dialog.
                showReminderDialog();
            }
        } else {
            // For older Android versions, no runtime notification permission is required.
            showReminderDialog();
        }
    }

    /**
     * Displays the ReminderDialogFragment which allows the user to set up workout reminders.
     */
    private void showReminderDialog() {
        ReminderDialogFragment dialog = new ReminderDialogFragment();
        dialog.show(getSupportFragmentManager(), "reminderDialog");
    }

    /**
     * Handles the click events for workout items.
     * Launches the appropriate activity based on the type of workout selected.
     *
     * @param type The selected WorkoutType.
     */
    @Override
    public void onWorkoutClick(WorkoutAdapter.WorkoutType type) {
        switch (type) {
            case RUNNING:
                openDistanceActivity("Running");
                break;
            case WALKING:
                openDistanceActivity("Walking");
                break;
            case CYCLING:
                openDistanceActivity("Cycling");
                break;
            case SQUATS:
                openBodyTrackerActivity();
                break;
            case PUSHUPS:
                openManualDataActivity("Push-ups");
                break;
            case PULLUPS:
                openManualDataActivity("Pull-ups");
                break;
        }
    }

    /**
     * Launches DistanceActivity with the specified activity type.
     *
     * @param activityType The type of distance-based activity (e.g., Running, Walking, Cycling).
     */
    private void openDistanceActivity(String activityType) {
        Intent intent = new Intent(this, DistanceActivity.class);
        intent.putExtra("type", activityType);
        startActivity(intent);
    }

    /**
     * Launches BodyTrackerActivity for tracking squats.
     */
    private void openBodyTrackerActivity() {
        Intent intent = new Intent(this, BodyTrackerActivity.class);
        startActivity(intent);
    }

    /**
     * Launches ManualDataActivity for exercises that require manual input (e.g., Push-ups or Pull-ups).
     *
     * @param exerciseType The exercise type to record.
     */
    private void openManualDataActivity(String exerciseType) {
        Intent intent = new Intent(this, ManualDataActivity.class);
        intent.putExtra("type", exerciseType);
        startActivity(intent);
    }

    private void showSnoozeSettingsDialog() {
        SnoozeSettingsDialogFragment dialog = new SnoozeSettingsDialogFragment();
        dialog.show(getSupportFragmentManager(), "snoozeSettings");
    }

}

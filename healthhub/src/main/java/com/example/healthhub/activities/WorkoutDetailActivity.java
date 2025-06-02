package com.example.healthhub.activities;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.healthhub.database.WorkoutRepository;
import com.example.healthhub.databinding.ActivityWorkoutDetailBinding;
import com.example.healthhub.models.WorkoutDataEntity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class WorkoutDetailActivity extends AppCompatActivity {
    private static final String TAG = "WorkoutDetailActivity";

    private ActivityWorkoutDetailBinding binding;
    private WorkoutRepository repository;
    private ExecutorService executorService;
    private Handler mainHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityWorkoutDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        executorService = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());

        repository = new WorkoutRepository(this);

        initializeViews();

        int workoutId = getIntent().getIntExtra("workout_id", -1);
        if (workoutId != -1) {
            loadWorkoutData(workoutId);
        } else {
            finish();
        }
    }

    private void initializeViews() {
        binding.backButton.setOnClickListener(v -> finish());
        binding.deleteButton.setOnClickListener(v -> showDeleteConfirmationDialog());
    }

    private void showDeleteConfirmationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Delete Workout");
        builder.setMessage("Are you sure you want to delete this workout? This action cannot be undone.");
        builder.setPositiveButton("Delete", (dialog, which) -> deleteWorkout());
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void deleteWorkout() {
        int workoutId = getIntent().getIntExtra("workout_id", -1);
        if (workoutId != -1) {
            binding.deleteButton.setEnabled(false);

            repository.deleteWorkoutById(workoutId, success -> {
                mainHandler.post(() -> {
                    if (success) {
                        Toast.makeText(WorkoutDetailActivity.this, "Workout deleted successfully", Toast.LENGTH_SHORT).show();
                        setResult(RESULT_OK);
                        finish();
                    } else {
                        Toast.makeText(WorkoutDetailActivity.this, "Failed to delete workout", Toast.LENGTH_SHORT).show();
                        binding.deleteButton.setEnabled(true);
                    }
                });
            });
        }
    }

    private void loadWorkoutData(int workoutId) {
        executorService.execute(() -> {
            repository.getWorkoutById(workoutId, workout -> {
                if (workout != null) {
                    mainHandler.post(() -> displayWorkoutData(workout));
                } else {
                    mainHandler.post(this::finish);
                }
            });
        });
    }

    private void displayWorkoutData(WorkoutDataEntity workout) {
        binding.workoutTitle.setText(workout.getActivityType());

        SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, MMM d, yyyy", Locale.getDefault());
        binding.workoutDate.setText(dateFormat.format(new Date(workout.getStartTime())));

        long durationMillis = workout.getEndTime() - workout.getStartTime();
        long minutes = (durationMillis / 1000) / 60;
        long seconds = (durationMillis / 1000) % 60;
        binding.workoutDuration.setText(String.format(Locale.getDefault(), "%d:%02d", minutes, seconds));

        binding.heartRateValue.setText(String.format(Locale.getDefault(), "%d bpm", workout.getHeartRate()));
        binding.caloriesValue.setText(String.format(Locale.getDefault(), "%.0f kcal", workout.getCalories()));

        boolean isCardioWorkout = isCardioWorkout(workout);
        if (isCardioWorkout) {
            binding.distanceContainer.setVisibility(View.VISIBLE);
            binding.speedContainer.setVisibility(View.VISIBLE);
            binding.strengthContainer.setVisibility(View.GONE);

            binding.distanceValue.setText(String.format(Locale.getDefault(), "%.2f km", workout.getTotalDistance() / 1000));
            binding.speedValue.setText(String.format(Locale.getDefault(), "%.1f km/h", workout.getSpeed()));
        } else {
            binding.distanceContainer.setVisibility(View.GONE);
            binding.speedContainer.setVisibility(View.GONE);
            binding.strengthContainer.setVisibility(View.VISIBLE);

            binding.setsValue.setText(String.valueOf(workout.getSets()));
            binding.repsPerSetValue.setText(String.valueOf(workout.getRepsPerSet()));
            binding.totalRepsValue.setText(String.valueOf(workout.getTotalReps()));
        }
    }

    private boolean isCardioWorkout(WorkoutDataEntity workout) {
        String type = workout.getActivityType().toLowerCase();
        return workout.getTotalDistance() > 0 ||
                type.contains("run") ||
                type.contains("walk") ||
                type.contains("cycling") ||
                type.contains("cardio");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executorService.shutdown();
    }
}
package com.example.healthhub.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.healthhub.R;
import com.example.healthhub.adapters.WorkoutAdapter;
import com.example.healthhub.auth.AuthManager;
import com.example.healthhub.database.WorkoutRepository;
import com.example.healthhub.models.WorkoutDataEntity;
import com.example.healthhub.notifications.CompanionDataReceiver;
import com.example.healthhub.databinding.ActivityMainBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity implements WorkoutAdapter.OnItemClickListener {

    private ActivityMainBinding binding;
    private CompanionDataReceiver companionDataReceiver;
    private WorkoutRepository repository;
    private WorkoutAdapter adapter;
    private ExecutorService executorService;
    private Handler mainHandler;
    private AuthManager authManager;

    private final ActivityResultLauncher<Intent> detailActivityLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK) {
                            loadWorkoutData();
                        }
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        executorService = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());

        authManager = new AuthManager(this);

        if (!authManager.isLoggedIn()) {
            navigateToLogin();
            return;
        }

        String userName = authManager.getCurrentUserName();
        if (userName != null && !userName.isEmpty()) {
            binding.appTitle.setText(getString(R.string.welcome_user, userName));
        }

        repository = new WorkoutRepository(this);

        binding.workoutRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new WorkoutAdapter(new ArrayList<>(), this);
        binding.workoutRecyclerView.setAdapter(adapter);

        binding.refreshButton.setOnClickListener(v -> loadWorkoutData());

        companionDataReceiver = new CompanionDataReceiver(this);
        companionDataReceiver.register();

        loadWorkoutData();
    }

    @Override
    public void onItemClick(int workoutId) {
        Intent intent = new Intent(this, WorkoutDetailActivity.class);
        intent.putExtra("workout_id", workoutId);
        detailActivityLauncher.launch(intent);
    }

    private void loadWorkoutData() {
        Toast.makeText(this, "Loading workouts...", Toast.LENGTH_SHORT).show();

        repository.getAllWorkouts(workouts -> {
            mainHandler.post(() -> {
                adapter.updateWorkouts(workouts);

                if (workouts == null || workouts.isEmpty()) {
                    binding.emptyState.setVisibility(View.VISIBLE);
                } else {
                    binding.emptyState.setVisibility(View.GONE);
                }

                updateStats(workouts);
            });
        });
    }

    private void updateStats(List<WorkoutDataEntity> workouts) {
        if (workouts == null || workouts.isEmpty()) {
            return;
        }

        long currentTime = System.currentTimeMillis();
        long oneWeekMillis = 7 * 24 * 60 * 60 * 1000L;
        int weeklyCount = 0;
        float calories = 0;

        for (WorkoutDataEntity workout : workouts) {
            if (currentTime - workout.getStartTime() <= oneWeekMillis) {
                weeklyCount++;
            }
            calories += workout.getCalories();
        }

        binding.thisWeekCount.setText(String.valueOf(weeklyCount));
        binding.totalCount.setText(String.valueOf(workouts.size()));
        binding.totalCalories.setText(String.valueOf(Math.round(calories)));
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.menu_logout) {
            logout();
            return true;
        }
        else if (itemId == R.id.menu_meals) {
            Intent intent = new Intent(this, MealScreenActivity.class);
            startActivity(intent);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void logout() {
        Toast.makeText(this, "Logging out...", Toast.LENGTH_SHORT).show();
        authManager.logout();
        navigateToLogin();
    }

    private void navigateToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        companionDataReceiver.unregister();
        executorService.shutdown();
    }
}
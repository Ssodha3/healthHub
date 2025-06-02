package com.example.healthhub.activities;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.healthhub.R;
import com.example.healthhub.adapters.MealHistoryAdapter;
import com.example.healthhub.database.MealRepository;
import com.example.healthhub.databinding.ActivityMealHistoryBinding;

import java.util.ArrayList;

public class MealHistoryActivity extends AppCompatActivity {

    private ActivityMealHistoryBinding binding;
    private MealHistoryAdapter adapter;
    private MealRepository mealRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMealHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Set up action bar
        getSupportActionBar().setTitle(R.string.meal_history_title);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // Initialize repository
        mealRepository = new MealRepository(this);

        // Set up RecyclerView
        binding.mealHistoryRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MealHistoryAdapter(new ArrayList<>());
        binding.mealHistoryRecyclerView.setAdapter(adapter);

        // Load meal history
        loadMealHistory();
    }

    private void loadMealHistory() {
        // Show loading indicator
        binding.progressBar.setVisibility(View.VISIBLE);

        // Load meals from repository
        mealRepository.getAllMeals(meals -> {
            runOnUiThread(() -> {
                binding.progressBar.setVisibility(View.GONE);

                if (meals != null && !meals.isEmpty()) {
                    adapter.updateMeals(meals);
                    binding.emptyView.setVisibility(View.GONE);
                } else {
                    binding.emptyView.setVisibility(View.VISIBLE);
                }
            });
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
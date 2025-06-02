package com.example.healthhub.database;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

import com.example.healthhub.models.MealEntry;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MealRepository {
    private final Context context;
    private final ExecutorService executorService;
    private final Handler mainHandler;

    public MealRepository(Context context) {
        this.context = context;
        this.executorService = Executors.newSingleThreadExecutor();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public interface MealDataCallback {
        void onMealsLoaded(List<MealEntry> meals);
    }

    public void getAllMeals(MealDataCallback callback) {
        executorService.execute(() -> {
            // This is a placeholder implementation using SharedPreferences
            // In a real app, you would use Room database to store and retrieve meals
            List<MealEntry> meals = loadMealsFromPrefs();

            mainHandler.post(() -> callback.onMealsLoaded(meals));
        });
    }

    public void saveMeal(String mealType, String details, int calories) {
        executorService.execute(() -> {
            // Placeholder implementation using SharedPreferences
            SharedPreferences prefs = context.getSharedPreferences("meal_history", Context.MODE_PRIVATE);
            int mealCount = prefs.getInt("meal_count", 0);
            int newId = mealCount + 1;
            long timestamp = System.currentTimeMillis();

            SharedPreferences.Editor editor = prefs.edit();
            editor.putInt("meal_count", newId);
            editor.putString("meal_" + newId + "_type", mealType);
            editor.putString("meal_" + newId + "_details", details);
            editor.putLong("meal_" + newId + "_timestamp", timestamp);
            editor.putInt("meal_" + newId + "_calories", calories);
            editor.apply();
        });
    }

    private List<MealEntry> loadMealsFromPrefs() {
        SharedPreferences prefs = context.getSharedPreferences("meal_history", Context.MODE_PRIVATE);
        int mealCount = prefs.getInt("meal_count", 0);
        List<MealEntry> meals = new ArrayList<>();

        for (int i = mealCount; i > 0; i--) {
            String type = prefs.getString("meal_" + i + "_type", "");
            String details = prefs.getString("meal_" + i + "_details", "");
            long timestamp = prefs.getLong("meal_" + i + "_timestamp", 0);
            int calories = prefs.getInt("meal_" + i + "_calories", 0);

            meals.add(new MealEntry(i, type, details, timestamp, calories));
        }

        return meals;
    }
}
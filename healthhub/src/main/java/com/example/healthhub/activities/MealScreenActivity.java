package com.example.healthhub.activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import android.content.Intent;
import android.os.Bundle;

import com.example.healthhub.R;

public class MealScreenActivity extends AppCompatActivity {

    CardView cardVeg, cardNonVeg, cardVegan;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meal_screen);

        // Set action bar title
        getSupportActionBar().setTitle("Meal Planner");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        cardVeg = findViewById(R.id.cardVeg);
        cardNonVeg = findViewById(R.id.cardNonVeg);
        cardVegan = findViewById(R.id.cardVegan);

        // Handle Veg Meal Card Click
        cardVeg.setOnClickListener(view -> {
            Intent intent = new Intent(MealScreenActivity.this, MealDetailActivity.class);
            intent.putExtra("mealType", 0); // 0 for Veg
            startActivity(intent);
        });

        // Handle Non-Veg Meal Card Click
        cardNonVeg.setOnClickListener(view -> {
            Intent intent = new Intent(MealScreenActivity.this, MealDetailActivity.class);
            intent.putExtra("mealType", 1); // 1 for Non-Veg
            startActivity(intent);
        });

        // Handle Vegan Meal Card Click
        cardVegan.setOnClickListener(view -> {
            Intent intent = new Intent(MealScreenActivity.this, MealDetailActivity.class);
            intent.putExtra("mealType", 2); // 2 for Vegan
            startActivity(intent);
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
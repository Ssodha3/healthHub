package com.example.healthhub.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.healthhub.database.MealRepository;
import com.example.healthhub.databinding.ActivityMealDetailBinding;

public class MealDetailActivity extends AppCompatActivity {

    private ActivityMealDetailBinding binding;
    private MealRepository mealRepository;
    private int mealType;
    private String details;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMealDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Set action bar title and back button
        getSupportActionBar().setTitle("Meal Details");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // Initialize repository
        mealRepository = new MealRepository(this);

        // Get meal type from intent
        mealType = getIntent().getIntExtra("mealType", 0);

        // Load meal details
        loadMealDetails();

        // Set up buttons
        binding.addButton.setOnClickListener(v -> {
            addMealToHistory();
        });

        binding.viewHistoryButton.setOnClickListener(v -> {
            navigateToMealHistory();
        });
    }

    private void loadMealDetails() {
        details = "";

        switch (mealType) {
            case 0:
                details = "🥦 Vegetarian Meals: \n\n" +
                        "1. Paneer Stir-Fry with Quinoa & Veggies\n" +
                        "• Paneer marinate in yogurt\n" +
                        "• boil quinoa\n" +
                        "• bell peppers, broccoli other Veggies as per choice\n" +
                        "• Stir-fry with olive oil, garlic, soy sauce\n\n" +
                        // Rest of vegetarian details...
                        "2. Moong Dal + Brown Rice + Salad\n" +
                        "• Boiled dal (with limited spices)\n" +
                        "• brown rice\n" +
                        "• cucumber, tomato and other veggies for salad\n\n" +
                        "Protein Options:\n" +
                        "-Paneer \n" +
                        "-Greek yogurt\n" +
                        "-Nuts\n\n" +
                        "Avoid:\n" +
                        "-Fried food\n" +
                        "-sweets \n" +
                        "-white bread\n\n" +
                        "Cheat Meal Options:\n" +
                        "-Pizza(Thin crush with Lots of Veggies)\n" +
                        "-Panner Sabzi and Roti\n";
                break;

            case 1:
                details = "🍗 Non-Vegetarian Meals:\n\n" +
                        // Non-veg meal details...
                        "1. Grilled Chicken with Brown Rice & Broccoli\n" +
                        "• Lemon-marinated chicken\n" +
                        "• steamed broccoli and other veggies\n" +
                        "• Boiled Brown Rice\n" +
                        "• Stir-fry with olive oil and soy sauce \n\n" +
                        "2. Boiled Eggs + Roti + Spinach\n" +
                        "• Whole wheat roti\n" +
                        "• sautéed spinach\n" +
                        "• Boiled Eggs - 3\n\n" +
                        "Protein Options:\n" +
                        "-Chicken\n" +
                        "-Fish\n" +
                        "-Eggs\n\n" +
                        "Avoid:\n" +
                        "-Fried chicken\n" +
                        "-creamy gravies\n\n" +
                        "Cheat Meal Options:\n" +
                        "-Biryani\n" +
                        "-Kebab wrap\n\n";
                break;

            case 2:
                details = "🥗 Vegan Meals:\n\n" +
                        // Vegan meal details...
                        "1. Tofu & Chickpea Buddha Bowl\n" +
                        "• Boil Quinoa and chickpeas\n" +
                        "• Stir-fry tofu\n" +
                        "• mix all with avocado and tahini dressing\n\n" +
                        "2. Lentil Soup + Millet Roti + Veggies\n" +
                        "• Masoor dal soup\n" +
                        "• bajra/jowar roti\n" +
                        "• mix veggies salad\n\n" +
                        "Protein Options:\n " +
                        "-Tofu\n" +
                        "-Chickpeas\n" +
                        "-Beans\n\n" +
                        "Avoid:\n" +
                        "-Coconut cream\n" +
                        "-sugary snacks\n\n" +
                        "Cheat Meal:\n" +
                        "-Vegan burger\n" +
                        "-Sweet Potato fries\n\n";
                break;
        }

        binding.mealDetails.setText(details);
    }

    private void addMealToHistory() {
        String mealTypeName;
        int calories;

        switch (mealType) {
            case 1:
                mealTypeName = "Non-Vegetarian Meal";
                calories = 550;
                break;
            case 2:
                mealTypeName = "Vegan Meal";
                calories = 400;
                break;
            case 0:
            default:
                mealTypeName = "Vegetarian Meal";
                calories = 450;
                break;
        }

        // Extract the first line as meal details
        String mealDetails = details.split("\n\n")[0];

        // Save the meal
        mealRepository.saveMeal(mealTypeName, mealDetails, calories);

        // Show success toast
        Toast.makeText(this, "Meal Added to Your Plan!", Toast.LENGTH_SHORT).show();
    }

    private void navigateToMealHistory() {
        Intent intent = new Intent(this, MealHistoryActivity.class);
        startActivity(intent);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
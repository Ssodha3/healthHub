package com.example.healthhub.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.healthhub.databinding.ItemMealHistoryBinding;
import com.example.healthhub.models.MealEntry;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MealHistoryAdapter extends RecyclerView.Adapter<MealHistoryAdapter.MealViewHolder> {

    private List<MealEntry> meals;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("MMM d, yyyy 'at' h:mm a", Locale.getDefault());

    public MealHistoryAdapter(List<MealEntry> meals) {
        this.meals = meals;
    }

    @NonNull
    @Override
    public MealViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMealHistoryBinding binding = ItemMealHistoryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new MealViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull MealViewHolder holder, int position) {
        MealEntry meal = meals.get(position);
        holder.bind(meal);
    }

    @Override
    public int getItemCount() {
        return meals.size();
    }

    public void updateMeals(List<MealEntry> newMeals) {
        this.meals = newMeals;
        notifyDataSetChanged();
    }

    class MealViewHolder extends RecyclerView.ViewHolder {
        private final ItemMealHistoryBinding binding;

        public MealViewHolder(ItemMealHistoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(MealEntry meal) {
            binding.mealTypeText.setText(meal.getMealType());
            binding.mealDateText.setText(dateFormat.format(new Date(meal.getTimestamp())));
            binding.mealDetailsText.setText(meal.getDetails());
            binding.caloriesText.setText(meal.getCalories() + " kcal");
        }
    }
}
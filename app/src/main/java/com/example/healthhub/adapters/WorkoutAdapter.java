package com.example.healthhub.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.healthhub.databinding.ItemWorkoutBinding;

import java.util.List;

/**
 * WorkoutAdapter is a RecyclerView.Adapter that displays a list of workout items.
 * Each item shows a workout name and icon. When an item is clicked, the listener
 * is notified of the selected workout type.
 *
 * This version uses view binding to simplify accessing views in the item layout.
 */
public class WorkoutAdapter extends RecyclerView.Adapter<WorkoutAdapter.WorkoutViewHolder> {

    /**
     * WorkoutItem represents a single workout item, including its display name,
     * associated icon resource, and the type of workout.
     */
    public static class WorkoutItem {
        private final String name;
        private final int iconResId;
        private final WorkoutType type;

        public WorkoutItem(String name, int iconResId, WorkoutType type) {
            this.name = name;
            this.iconResId = iconResId;
            this.type = type;
        }

        // Getter for workout name.
        public String getName() {
            return name;
        }

        // Getter for workout icon resource ID.
        public int getIconResId() {
            return iconResId;
        }

        // Getter for workout type.
        public WorkoutType getType() {
            return type;
        }
    }

    /**
     * WorkoutType defines the different types of workouts.
     */
    public enum WorkoutType {
        RUNNING, WALKING, CYCLING, SQUATS, PUSHUPS, PULLUPS
    }

    private final List<WorkoutItem> workouts;
    private final Context context;
    private final OnWorkoutClickListener listener;

    /**
     * Interface to handle workout item clicks.
     */
    public interface OnWorkoutClickListener {
        void onWorkoutClick(WorkoutType type);
    }

    /**
     * Constructor for the adapter.
     *
     * @param context   The context in which the adapter is created.
     * @param workouts  The list of workout items to display.
     * @param listener  Listener to notify when a workout item is clicked.
     */
    public WorkoutAdapter(Context context, List<WorkoutItem> workouts, OnWorkoutClickListener listener) {
        this.context = context;
        this.workouts = workouts;
        this.listener = listener;
    }

    @NonNull
    @Override
    public WorkoutViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the layout using view binding.
        ItemWorkoutBinding binding = ItemWorkoutBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false);
        return new WorkoutViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull WorkoutViewHolder holder, int position) {
        // Get the current workout item.
        WorkoutItem workout = workouts.get(position);
        // Bind the workout name to the corresponding TextView.
        holder.binding.workoutName.setText(workout.getName());
        // Set the workout icon from resource.
        holder.binding.workoutIcon.setImageResource(workout.getIconResId());

        // Set a click listener on the itemView that triggers the callback.
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onWorkoutClick(workout.getType());
            }
        });
    }

    @Override
    public int getItemCount() {
        // Return the total number of workout items.
        return workouts.size();
    }

    /**
     * WorkoutViewHolder holds the binding for an individual workout item.
     */
    static class WorkoutViewHolder extends RecyclerView.ViewHolder {
        // View binding reference for the workout item layout.
        final ItemWorkoutBinding binding;

        public WorkoutViewHolder(@NonNull ItemWorkoutBinding binding) {
            // Call the superclass constructor with the root view.
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}

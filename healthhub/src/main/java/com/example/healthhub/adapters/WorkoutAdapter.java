package com.example.healthhub.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.healthhub.databinding.WorkoutItemBinding;
import com.example.healthhub.models.WorkoutDataEntity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class WorkoutAdapter extends RecyclerView.Adapter<WorkoutAdapter.WorkoutViewHolder> {

    private List<WorkoutDataEntity> workouts;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(int workoutId);
    }

    public WorkoutAdapter(List<WorkoutDataEntity> workouts, OnItemClickListener listener) {
        this.workouts = workouts;
        this.listener = listener;
    }

    @NonNull
    @Override
    public WorkoutViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        WorkoutItemBinding binding = WorkoutItemBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false);
        return new WorkoutViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull WorkoutViewHolder holder, int position) {
        WorkoutDataEntity workout = workouts.get(position);

        holder.binding.activityType.setText(workout.getActivityType());

        String startTime = dateFormat.format(new Date(workout.getStartTime()));
        String endTime = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date(workout.getEndTime()));
        holder.binding.timeRange.setText(startTime + " - " + endTime);

        StringBuilder stats = new StringBuilder();
        stats.append("Calories: ").append(Math.round(workout.getCalories())).append(" kcal");

        if (workout.getTotalDistance() > 0) {
            float distanceKm = workout.getTotalDistance() / 1000f;
            stats.append("\nDistance: ").append(String.format("%.2f", distanceKm)).append(" km");
        }

        if (workout.getHeartRate() > 0) {
            stats.append("\nHeart Rate: ").append(workout.getHeartRate()).append(" bpm");
        }

        if (workout.getSquatCount() > 0) {
            stats.append("\nSquats: ").append(workout.getSquatCount());
        }

        if (workout.getSets() > 0) {
            stats.append("\nSets: ").append(workout.getSets());
            stats.append(" • Reps: ").append(workout.getTotalReps());
        }

        holder.binding.stats.setText(stats.toString());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(workout.getId());
            }
        });
    }

    @Override
    public int getItemCount() {
        return workouts != null ? workouts.size() : 0;
    }

    public void updateWorkouts(List<WorkoutDataEntity> newWorkouts) {
        this.workouts = newWorkouts;
        notifyDataSetChanged();
    }

    static class WorkoutViewHolder extends RecyclerView.ViewHolder {
        final WorkoutItemBinding binding;

        public WorkoutViewHolder(@NonNull WorkoutItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
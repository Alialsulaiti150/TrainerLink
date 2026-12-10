package com.trainerlink.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.trainerlink.app.databinding.ItemWorkoutBinding;
import com.trainerlink.app.models.Workout;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class WorkoutAdapter extends RecyclerView.Adapter<WorkoutAdapter.WorkoutViewHolder> {

    private List<Workout> workouts = new ArrayList<>();
    private final OnWorkoutClickListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());

    public interface OnWorkoutClickListener {
        void onWorkoutClick(Workout workout);
    }

    public WorkoutAdapter(OnWorkoutClickListener listener) {
        this.listener = listener;
    }

    public void setWorkouts(List<Workout> workouts) {
        this.workouts = workouts;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public WorkoutViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemWorkoutBinding binding = ItemWorkoutBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new WorkoutViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull WorkoutViewHolder holder, int position) {
        holder.bind(workouts.get(position));
    }

    @Override
    public int getItemCount() {
        return workouts.size();
    }

    class WorkoutViewHolder extends RecyclerView.ViewHolder {

        private final ItemWorkoutBinding binding;

        WorkoutViewHolder(ItemWorkoutBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Workout workout) {
            binding.tvWorkoutName.setText(workout.getName());

            if (workout.getNotes() != null && !workout.getNotes().isEmpty()) {
                binding.tvWorkoutNotes.setText(workout.getNotes());
                binding.tvWorkoutNotes.setVisibility(View.VISIBLE);
            } else {
                binding.tvWorkoutNotes.setVisibility(View.GONE);
            }

            binding.tvDate.setText(dateFormat.format(new Date(workout.getCreatedAt())));

            if (workout.getClientId() != null && !workout.getClientId().isEmpty()) {
                binding.ivAssignedIcon.setVisibility(View.VISIBLE);
                binding.tvAssigned.setVisibility(View.VISIBLE);
            } else {
                binding.ivAssignedIcon.setVisibility(View.GONE);
                binding.tvAssigned.setVisibility(View.GONE);
            }

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onWorkoutClick(workout);
                }
            });
        }
    }
}

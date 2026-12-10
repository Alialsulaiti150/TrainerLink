package com.trainerlink.app.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.trainerlink.app.R;
import com.trainerlink.app.databinding.ItemClientWorkoutBinding;

import java.util.ArrayList;
import java.util.List;

public class ClientWorkoutAdapter extends RecyclerView.Adapter<ClientWorkoutAdapter.ViewHolder> {

    private List<WorkoutProgress> workouts = new ArrayList<>();

    public static class WorkoutProgress {
        public final String id;
        public final String name;
        public final int totalExercises;
        public final int completedExercises;

        public WorkoutProgress(String id, String name, int totalExercises, int completedExercises) {
            this.id = id;
            this.name = name;
            this.totalExercises = totalExercises;
            this.completedExercises = completedExercises;
        }
    }

    public void setWorkouts(List<WorkoutProgress> workouts) {
        this.workouts = workouts;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemClientWorkoutBinding binding = ItemClientWorkoutBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(workouts.get(position));
    }

    @Override
    public int getItemCount() {
        return workouts.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        private final ItemClientWorkoutBinding binding;

        ViewHolder(ItemClientWorkoutBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(WorkoutProgress item) {
            binding.tvWorkoutName.setText(item.name);
            binding.tvExerciseProgress.setText(
                    binding.getRoot().getContext().getString(
                            R.string.exercise_done_format,
                            item.completedExercises,
                            item.totalExercises));
        }
    }
}

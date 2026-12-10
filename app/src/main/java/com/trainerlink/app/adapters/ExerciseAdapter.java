package com.trainerlink.app.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.trainerlink.app.databinding.ItemExerciseEditBinding;
import com.trainerlink.app.models.Exercise;

import java.util.List;

public class ExerciseAdapter extends RecyclerView.Adapter<ExerciseAdapter.ExerciseViewHolder> {

    private final List<Exercise> exercises;
    private final OnExerciseRemoveListener listener;

    public interface OnExerciseRemoveListener {
        void onRemove(int position);
    }

    public ExerciseAdapter(List<Exercise> exercises, OnExerciseRemoveListener listener) {
        this.exercises = exercises;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ExerciseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemExerciseEditBinding binding = ItemExerciseEditBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ExerciseViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ExerciseViewHolder holder, int position) {
        holder.bind(exercises.get(position));
    }

    @Override
    public int getItemCount() {
        return exercises.size();
    }

    class ExerciseViewHolder extends RecyclerView.ViewHolder {

        private final ItemExerciseEditBinding binding;

        ExerciseViewHolder(ItemExerciseEditBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Exercise exercise) {
            binding.tvExerciseName.setText(exercise.getName());
            binding.tvSets.setText(String.valueOf(exercise.getSets()));
            binding.tvReps.setText(String.valueOf(exercise.getReps()));
            binding.tvWeight.setText(String.valueOf(exercise.getWeight()));

            binding.btnRemove.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && listener != null) {
                    listener.onRemove(pos);
                }
            });
        }
    }
}

package com.trainerlink.app.adapters;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.trainerlink.app.R;
import com.trainerlink.app.databinding.ItemExerciseDetailBinding;
import com.trainerlink.app.models.Exercise;

import java.util.ArrayList;
import java.util.List;

public class ExerciseDetailAdapter extends RecyclerView.Adapter<ExerciseDetailAdapter.ExerciseDetailViewHolder> {

    private List<Exercise> exercises = new ArrayList<>();
    private final boolean isClient;
    private final OnExerciseCheckedListener listener;

    public interface OnExerciseCheckedListener {
        void onChecked(Exercise exercise, boolean checked);
    }

    public ExerciseDetailAdapter(boolean isClient, OnExerciseCheckedListener listener) {
        this.isClient = isClient;
        this.listener = listener;
    }

    public void setExercises(List<Exercise> exercises) {
        this.exercises = exercises;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ExerciseDetailViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemExerciseDetailBinding binding = ItemExerciseDetailBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ExerciseDetailViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ExerciseDetailViewHolder holder, int position) {
        holder.bind(exercises.get(position), position);
    }

    @Override
    public int getItemCount() {
        return exercises.size();
    }

    class ExerciseDetailViewHolder extends RecyclerView.ViewHolder {

        private final ItemExerciseDetailBinding binding;

        ExerciseDetailViewHolder(ItemExerciseDetailBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Exercise exercise, int position) {
            binding.tvNumber.setText(String.valueOf(position + 1));
            binding.tvExerciseName.setText(exercise.getName());
            binding.tvSets.setText(String.valueOf(exercise.getSets()));
            binding.tvReps.setText(String.valueOf(exercise.getReps()));
            binding.tvWeight.setText(String.valueOf(exercise.getWeight()));

            if (isClient) {
                binding.cbCompleted.setVisibility(View.VISIBLE);
                binding.cbCompleted.setOnCheckedChangeListener(null);
                binding.cbCompleted.setChecked(exercise.isCompleted());
                applyCompletedState(exercise.isCompleted(), false);

                binding.cbCompleted.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    applyCompletedState(isChecked, true);
                    if (listener != null) {
                        listener.onChecked(exercise, isChecked);
                    }
                });
            } else {
                binding.cbCompleted.setVisibility(View.GONE);
                binding.cardExercise.setCardBackgroundColor(
                        ContextCompat.getColor(binding.getRoot().getContext(), R.color.card_background));
            }
        }

        private void applyCompletedState(boolean completed, boolean animate) {
            int colorFrom = ContextCompat.getColor(binding.getRoot().getContext(),
                    completed ? R.color.card_background : R.color.success_light);
            int colorTo = ContextCompat.getColor(binding.getRoot().getContext(),
                    completed ? R.color.success_light : R.color.card_background);

            if (animate) {
                ValueAnimator colorAnim = ValueAnimator.ofObject(new ArgbEvaluator(), colorFrom, colorTo);
                colorAnim.setDuration(250);
                colorAnim.addUpdateListener(animator ->
                        binding.cardExercise.setCardBackgroundColor((int) animator.getAnimatedValue()));
                colorAnim.start();
            } else {
                binding.cardExercise.setCardBackgroundColor(colorTo);
            }

            float alpha = completed ? 0.6f : 1.0f;
            binding.tvExerciseName.setAlpha(alpha);
            binding.badgeRow.setAlpha(alpha);
        }
    }
}

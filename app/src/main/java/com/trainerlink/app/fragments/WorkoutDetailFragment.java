package com.trainerlink.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.trainerlink.app.R;
import com.trainerlink.app.activities.MainActivity;
import com.trainerlink.app.adapters.ExerciseDetailAdapter;
import com.trainerlink.app.databinding.FragmentWorkoutDetailBinding;
import com.trainerlink.app.firebase.AuthManager;
import com.trainerlink.app.firebase.UserRepository;
import com.trainerlink.app.firebase.WorkoutRepository;
import com.trainerlink.app.models.Exercise;
import com.trainerlink.app.room.entities.ExerciseEntity;
import com.trainerlink.app.utils.Constants;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class WorkoutDetailFragment extends Fragment {

    private FragmentWorkoutDetailBinding binding;
    private WorkoutRepository workoutRepository;
    private UserRepository userRepository;
    private ExerciseDetailAdapter exerciseAdapter;
    private String workoutId;
    private String userRole;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentWorkoutDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            workoutId = getArguments().getString(Constants.EXTRA_WORKOUT_ID);
        }
        if (workoutId == null) return;

        String currentUserId = AuthManager.getInstance().getCurrentUserId();
        if (currentUserId == null) return;

        workoutRepository = new WorkoutRepository(requireActivity().getApplication());
        userRepository = new UserRepository(requireActivity().getApplication());

        binding.progressLoading.setVisibility(View.VISIBLE);

        binding.btnBack.setOnClickListener(v -> goBack());

        userRepository.getCachedUser(currentUserId).observe(getViewLifecycleOwner(), user -> {
            if (user == null || user.getRole() == null) return;
            if (userRole != null) return;
            userRole = user.getRole();
            setupForRole();
        });
    }

    private void setupForRole() {
        boolean isTrainer = Constants.ROLE_TRAINER.equals(userRole);
        boolean isClient = Constants.ROLE_CLIENT.equals(userRole);

        exerciseAdapter = new ExerciseDetailAdapter(isClient, (exercise, checked) -> {
            Map<String, Object> updates = new HashMap<>();
            updates.put(Constants.FIELD_COMPLETED, checked);
            workoutRepository.updateExercise(workoutId, exercise.getId(), updates, task -> {});
        });

        binding.rvExercisesDetail.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvExercisesDetail.setAdapter(exerciseAdapter);

        if (isTrainer) {
            binding.trainerActions.setVisibility(View.VISIBLE);

            binding.btnEdit.setOnClickListener(v -> {
                CreateWorkoutFragment fragment = new CreateWorkoutFragment();
                Bundle args = new Bundle();
                args.putString(Constants.EXTRA_WORKOUT_ID, workoutId);
                fragment.setArguments(args);
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).navigateToFragment(fragment);
                }
            });

            binding.btnDelete.setOnClickListener(v -> showDeleteDialog());
        }

        observeWorkout();
        observeExercises();
        workoutRepository.syncExercisesByWorkoutId(workoutId, () -> {
            if (binding != null) {
                binding.progressLoading.setVisibility(View.GONE);
            }
        });
    }

    private void observeWorkout() {
        workoutRepository.getWorkoutById(workoutId).observe(getViewLifecycleOwner(), workout -> {
            if (workout == null || binding == null) return;
            binding.tvWorkoutName.setText(workout.getName());

            if (workout.getNotes() != null && !workout.getNotes().isEmpty()) {
                binding.tvNotes.setText(workout.getNotes());
                binding.tvNotes.setVisibility(View.VISIBLE);
            } else {
                binding.tvNotes.setVisibility(View.GONE);
            }

            binding.tvDate.setText(dateFormat.format(new Date(workout.getCreatedAt())));

            if (workout.getClientId() != null && !workout.getClientId().isEmpty()) {
                loadClientName(workout.getClientId());
            } else {
                binding.tvClientName.setText(R.string.unassigned);
            }
        });
    }

    private void loadClientName(String clientId) {
        userRepository.getCachedUser(clientId).observe(getViewLifecycleOwner(), user -> {
            if (binding == null) return;
            if (user != null && user.getName() != null) {
                binding.tvClientName.setText(user.getName());
            } else {
                binding.tvClientName.setText(R.string.unassigned);
            }
        });
    }

    private void observeExercises() {
        workoutRepository.getExercisesByWorkoutId(workoutId).observe(getViewLifecycleOwner(), entities -> {
            if (entities == null || binding == null) return;
            List<Exercise> exercises = new ArrayList<>();
            for (ExerciseEntity e : entities) {
                exercises.add(new Exercise(
                        e.getId(), e.getWorkoutId(), e.getName(),
                        e.getSets(), e.getReps(), e.getWeight(), e.isCompleted()));
            }
            exerciseAdapter.setExercises(exercises);
            binding.tvExerciseCount.setText(
                    String.format(Locale.getDefault(), getString(R.string.exercises_count_format), exercises.size()));

            if (exercises.isEmpty()) {
                binding.rvExercisesDetail.setVisibility(View.GONE);
                binding.tvEmptyExercises.setVisibility(View.VISIBLE);
            } else {
                binding.rvExercisesDetail.setVisibility(View.VISIBLE);
                binding.tvEmptyExercises.setVisibility(View.GONE);
            }
        });
    }

    private void showDeleteDialog() {
        new MaterialAlertDialogBuilder(requireContext(), R.style.RoundedDialogStyle)
                .setTitle(R.string.delete_workout)
                .setMessage(R.string.delete_workout_confirm)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete_label, (dialog, which) -> deleteWorkout())
                .show();
    }

    private void deleteWorkout() {
        workoutRepository.deleteWorkout(workoutId, task -> {
            if (binding == null) return;
            if (task != null && task.isSuccessful()) {
                Snackbar.make(binding.getRoot(), R.string.workout_deleted, Snackbar.LENGTH_SHORT).show();
                goBack();
            }
        });
    }

    private void goBack() {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).navigateToFragment(new WorkoutListFragment());
            ((MainActivity) getActivity()).selectBottomNavItem(R.id.nav_workouts);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

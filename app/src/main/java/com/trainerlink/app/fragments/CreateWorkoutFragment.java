package com.trainerlink.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;
import com.trainerlink.app.R;
import com.trainerlink.app.activities.MainActivity;
import com.trainerlink.app.adapters.ExerciseAdapter;
import com.trainerlink.app.databinding.FragmentCreateWorkoutBinding;
import com.trainerlink.app.firebase.AuthManager;
import com.trainerlink.app.firebase.FirestoreManager;
import com.trainerlink.app.firebase.UserRepository;
import com.trainerlink.app.firebase.WorkoutRepository;
import com.trainerlink.app.models.Exercise;
import com.trainerlink.app.models.User;
import com.trainerlink.app.models.Workout;
import com.trainerlink.app.room.entities.ExerciseEntity;
import com.trainerlink.app.room.entities.UserEntity;
import com.trainerlink.app.utils.Constants;
import com.trainerlink.app.utils.ValidationUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class CreateWorkoutFragment extends Fragment {

    private FragmentCreateWorkoutBinding binding;
    private ExerciseAdapter exerciseAdapter;
    private final ArrayList<Exercise> exercises = new ArrayList<>();
    private UserRepository userRepository;
    private WorkoutRepository workoutRepository;
    private String currentUserId;
    private String selectedClientId;
    private final List<User> clientList = new ArrayList<>();
    private boolean isEditMode = false;
    private String editWorkoutId;
    private long editCreatedAt;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCreateWorkoutBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        currentUserId = AuthManager.getInstance().getCurrentUserId();
        if (currentUserId == null) return;

        userRepository = new UserRepository(requireActivity().getApplication());
        workoutRepository = new WorkoutRepository(requireActivity().getApplication());

        if (getArguments() != null) {
            editWorkoutId = getArguments().getString(Constants.EXTRA_WORKOUT_ID);
            if (editWorkoutId != null) {
                isEditMode = true;
            }
        }

        exerciseAdapter = new ExerciseAdapter(exercises, position -> {
            exercises.remove(position);
            exerciseAdapter.notifyItemRemoved(position);
            updateExerciseEmptyState();
        });

        binding.rvExercises.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvExercises.setAdapter(exerciseAdapter);

        userRepository.getCachedClientsByTrainerId(currentUserId).observe(getViewLifecycleOwner(), entities -> {
            clientList.clear();
            if (entities != null) {
                for (UserEntity entity : entities) {
                    clientList.add(new User(
                            entity.getUid(), entity.getEmail(), entity.getName(),
                            entity.getRole(), entity.getTrainerCode(), entity.getTrainerId()));
                }
            }
        });
        userRepository.syncClientsByTrainerId(currentUserId);

        binding.btnBack.setOnClickListener(v -> goBack());
        binding.cardClientPicker.setOnClickListener(v -> showClientPicker());
        binding.btnAddExercise.setOnClickListener(v -> showAddExerciseDialog());
        binding.btnSave.setOnClickListener(v -> saveWorkout());

        if (isEditMode) {
            binding.tvTitle.setText(R.string.edit_workout);
            binding.btnSave.setText(R.string.update);
            loadWorkoutData();
        }

        updateExerciseEmptyState();
    }

    private void loadWorkoutData() {
        workoutRepository.getWorkoutById(editWorkoutId).observe(getViewLifecycleOwner(), workout -> {
            if (workout == null || binding == null) return;
            binding.etWorkoutName.setText(workout.getName());
            if (workout.getNotes() != null) {
                binding.etNotes.setText(workout.getNotes());
            }
            editCreatedAt = workout.getCreatedAt();
            selectedClientId = workout.getClientId();
            if (selectedClientId != null && !selectedClientId.isEmpty()) {
                userRepository.getCachedUser(selectedClientId).observe(getViewLifecycleOwner(), user -> {
                    if (user != null && user.getName() != null && binding != null) {
                        binding.tvSelectedClient.setText(user.getName());
                        binding.tvSelectedClient.setTextColor(requireContext().getColor(R.color.text_primary));
                    }
                });
            }
        });

        workoutRepository.getExercisesByWorkoutId(editWorkoutId).observe(getViewLifecycleOwner(), entities -> {
            if (entities == null || binding == null) return;
            if (!exercises.isEmpty()) return;
            for (ExerciseEntity e : entities) {
                exercises.add(new Exercise(
                        e.getId(), e.getWorkoutId(), e.getName(),
                        e.getSets(), e.getReps(), e.getWeight(), e.isCompleted()));
            }
            exerciseAdapter.notifyDataSetChanged();
            updateExerciseEmptyState();
        });

        workoutRepository.syncExercisesByWorkoutId(editWorkoutId);
    }

    private void updateExerciseEmptyState() {
        if (exercises.isEmpty()) {
            binding.tvEmptyExercises.setVisibility(View.VISIBLE);
            binding.rvExercises.setVisibility(View.GONE);
        } else {
            binding.tvEmptyExercises.setVisibility(View.GONE);
            binding.rvExercises.setVisibility(View.VISIBLE);
        }
    }

    private void showClientPicker() {
        ClientPickerBottomSheet sheet = new ClientPickerBottomSheet();
        sheet.setClients(clientList);
        sheet.setOnClientSelectedListener(client -> {
            selectedClientId = client.getUid();
            binding.tvSelectedClient.setText(client.getName());
            binding.tvSelectedClient.setTextColor(requireContext().getColor(R.color.text_primary));
        });
        sheet.show(getChildFragmentManager(), "client_picker");
    }

    private void showAddExerciseDialog() {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_add_exercise, null);

        TextInputLayout tilName = dialogView.findViewById(R.id.tilExerciseName);
        EditText etName = dialogView.findViewById(R.id.etExerciseName);
        EditText etSets = dialogView.findViewById(R.id.etSets);
        EditText etReps = dialogView.findViewById(R.id.etReps);
        EditText etWeight = dialogView.findViewById(R.id.etWeight);

        androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext(), R.style.RoundedDialogStyle)
                .setView(dialogView)
                .create();

        dialogView.findViewById(R.id.btnAddExercise).setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String sets = etSets.getText().toString().trim();
            String reps = etReps.getText().toString().trim();
            String weight = etWeight.getText().toString().trim();

            if (!ValidationUtils.isValidExerciseInput(name, sets, reps, weight)) {
                tilName.setError(name.isEmpty() ? getString(R.string.hint_exercise_name) : null);
                return;
            }

            Exercise exercise = new Exercise(
                    UUID.randomUUID().toString(),
                    "",
                    name,
                    Integer.parseInt(sets),
                    Integer.parseInt(reps),
                    Double.parseDouble(weight),
                    false
            );

            exercises.add(exercise);
            exerciseAdapter.notifyItemInserted(exercises.size() - 1);
            updateExerciseEmptyState();
            dialog.dismiss();
        });

        dialog.show();
    }

    private void saveWorkout() {
        String name = binding.etWorkoutName.getText() != null
                ? binding.etWorkoutName.getText().toString().trim() : "";
        String notes = binding.etNotes.getText() != null
                ? binding.etNotes.getText().toString().trim() : "";

        if (!ValidationUtils.isValidWorkoutName(name)) {
            binding.tilWorkoutName.setError(getString(R.string.hint_workout_name));
            return;
        }
        binding.tilWorkoutName.setError(null);

        if (exercises.isEmpty()) {
            Snackbar.make(binding.getRoot(), R.string.add_exercise_first, Snackbar.LENGTH_SHORT).show();
            return;
        }

        binding.btnSave.setEnabled(false);

        if (isEditMode) {
            updateWorkout(name, notes);
        } else {
            createWorkout(name, notes);
        }
    }

    private void createWorkout(String name, String notes) {
        String workoutId = UUID.randomUUID().toString();
        Workout workout = new Workout(
                workoutId, name, notes,
                currentUserId, selectedClientId,
                System.currentTimeMillis()
        );

        for (Exercise exercise : exercises) {
            exercise.setWorkoutId(workoutId);
        }

        workoutRepository.saveWorkout(workout, exercises, task -> {
            if (binding == null) return;
            binding.btnSave.setEnabled(true);
            if (task.isSuccessful()) {
                Snackbar.make(binding.getRoot(), R.string.workout_created, Snackbar.LENGTH_SHORT).show();
                goBack();
            } else {
                String msg = task.getException() != null ? task.getException().getMessage() : "Error";
                Snackbar.make(binding.getRoot(), msg, Snackbar.LENGTH_SHORT).show();
            }
        });
    }

    private void updateWorkout(String name, String notes) {
        Map<String, Object> updates = new HashMap<>();
        updates.put(Constants.FIELD_WORKOUT_NAME, name);
        updates.put(Constants.FIELD_NOTES, notes);
        updates.put(Constants.FIELD_CLIENT_ID, selectedClientId);

        FirestoreManager.getInstance().deleteExercisesByWorkoutId(editWorkoutId, deleteTask -> {
            for (Exercise exercise : exercises) {
                exercise.setWorkoutId(editWorkoutId);
                if (exercise.getId() == null || exercise.getId().isEmpty()) {
                    exercise.setId(UUID.randomUUID().toString());
                }
                FirestoreManager.getInstance().saveExercise(editWorkoutId, exercise, t -> {});
            }

            workoutRepository.updateWorkout(editWorkoutId, updates, task -> {
                if (binding == null) return;
                binding.btnSave.setEnabled(true);
                if (task.isSuccessful()) {
                    workoutRepository.replaceExercisesInRoom(editWorkoutId, exercises);
                    Snackbar.make(binding.getRoot(), R.string.workout_updated, Snackbar.LENGTH_SHORT).show();
                    navigateToDetail();
                } else {
                    String msg = task.getException() != null ? task.getException().getMessage() : "Error";
                    Snackbar.make(binding.getRoot(), msg, Snackbar.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void navigateToDetail() {
        WorkoutDetailFragment fragment = new WorkoutDetailFragment();
        Bundle args = new Bundle();
        args.putString(Constants.EXTRA_WORKOUT_ID, editWorkoutId);
        fragment.setArguments(args);
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).navigateToFragment(fragment);
        }
    }

    private void goBack() {
        if (isEditMode) {
            navigateToDetail();
        } else {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).selectBottomNavItem(R.id.nav_workouts);
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

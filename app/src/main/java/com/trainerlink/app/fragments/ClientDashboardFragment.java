package com.trainerlink.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.snackbar.Snackbar;
import com.trainerlink.app.R;
import com.trainerlink.app.activities.MainActivity;
import com.trainerlink.app.databinding.FragmentClientDashboardBinding;
import com.trainerlink.app.firebase.AuthManager;
import com.trainerlink.app.firebase.FirestoreManager;
import com.trainerlink.app.firebase.UserRepository;
import com.trainerlink.app.firebase.WorkoutRepository;
import com.trainerlink.app.room.entities.UserEntity;
import com.trainerlink.app.room.entities.WorkoutEntity;
import com.trainerlink.app.utils.Constants;

public class ClientDashboardFragment extends Fragment {

    private FragmentClientDashboardBinding binding;
    private UserRepository userRepository;
    private WorkoutRepository workoutRepository;
    private String currentUserId;
    private String todayWorkoutId;
    private boolean exercisesSynced;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentClientDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        currentUserId = AuthManager.getInstance().getCurrentUserId();
        if (currentUserId == null) return;

        userRepository = new UserRepository(requireActivity().getApplication());
        workoutRepository = new WorkoutRepository(requireActivity().getApplication());

        binding.progressLoading.setVisibility(View.VISIBLE);

        userRepository.syncCurrentUser(() -> {
            if (binding != null) {
                binding.progressLoading.setVisibility(View.GONE);
            }
        });

        userRepository.getCachedUser(currentUserId).observe(getViewLifecycleOwner(), user -> {
            if (user == null) return;
            if (user.getName() != null) {
                binding.tvClientName.setText(user.getName());
            }
            updateSectionVisibility(user);
        });

        binding.tvViewDetails.setOnClickListener(v -> openTodayWorkout());
        binding.cardTodayWorkout.setOnClickListener(v -> openTodayWorkout());
        binding.btnConnect.setOnClickListener(v -> attemptConnect());
    }

    private void openTodayWorkout() {
        if (todayWorkoutId == null) return;
        WorkoutDetailFragment fragment = new WorkoutDetailFragment();
        Bundle args = new Bundle();
        args.putString(Constants.EXTRA_WORKOUT_ID, todayWorkoutId);
        fragment.setArguments(args);
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).navigateToFragment(fragment);
        }
    }

    private void updateSectionVisibility(UserEntity user) {
        if (user.getTrainerId() != null && !user.getTrainerId().isEmpty()) {
            binding.noTrainerSection.setVisibility(View.GONE);
            binding.trainerLinkedSection.setVisibility(View.VISIBLE);
            loadLinkedData();
        } else {
            binding.noTrainerSection.setVisibility(View.VISIBLE);
            binding.trainerLinkedSection.setVisibility(View.GONE);
        }
    }

    private void loadLinkedData() {
        workoutRepository.syncWorkoutsByClientId(currentUserId);

        workoutRepository.getWorkoutsByClientId(currentUserId).observe(getViewLifecycleOwner(), workouts -> {
            if (workouts == null || binding == null) return;
            binding.tvAssignedCount.setText(String.valueOf(workouts.size()));

            if (!workouts.isEmpty()) {
                todayWorkoutId = workouts.get(0).getId();
                binding.cardTodayWorkout.setVisibility(View.VISIBLE);
                binding.emptyWorkoutState.setVisibility(View.GONE);
                binding.tvWorkoutName.setText(workouts.get(0).getName());
                binding.tvWorkoutNotes.setText(workouts.get(0).getNotes());

                if (!exercisesSynced) {
                    exercisesSynced = true;
                    for (WorkoutEntity w : workouts) {
                        workoutRepository.syncExercisesByWorkoutId(w.getId());
                    }
                }
            } else {
                todayWorkoutId = null;
                binding.cardTodayWorkout.setVisibility(View.GONE);
                binding.emptyWorkoutState.setVisibility(View.VISIBLE);
            }
        });

        workoutRepository.getCompletedExerciseCountByClientId(currentUserId).observe(getViewLifecycleOwner(), count -> {
            if (binding != null && count != null) {
                binding.tvCompletedCount.setText(String.valueOf(count));
            }
        });
    }

    private void attemptConnect() {
        String code = binding.etInviteCode.getText() != null
                ? binding.etInviteCode.getText().toString().trim() : "";

        if (code.isEmpty() || code.length() != Constants.INVITE_CODE_LENGTH) {
            binding.tilInviteCode.setError(getString(R.string.invalid_invite_code));
            return;
        }

        binding.tilInviteCode.setError(null);
        binding.btnConnect.setEnabled(false);

        FirestoreManager.getInstance().getTrainerByCode(code, querySnapshot -> {
            if (querySnapshot != null && !querySnapshot.isEmpty()) {
                String trainerId = querySnapshot.getDocuments().get(0).getString(Constants.FIELD_UID);
                if (trainerId != null) {
                    userRepository.linkClientToTrainer(currentUserId, trainerId, code, task -> {
                        binding.btnConnect.setEnabled(true);
                        if (task != null && task.isSuccessful()) {
                            Snackbar.make(binding.getRoot(),
                                    getString(R.string.connected_success),
                                    Snackbar.LENGTH_LONG).show();
                            userRepository.syncCurrentUser();
                        }
                    });
                }
            } else {
                binding.btnConnect.setEnabled(true);
                binding.tilInviteCode.setError(getString(R.string.invalid_invite_code));
            }
        }, e -> {
            binding.btnConnect.setEnabled(true);
            binding.tilInviteCode.setError(getString(R.string.invalid_invite_code));
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

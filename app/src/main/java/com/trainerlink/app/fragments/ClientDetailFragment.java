package com.trainerlink.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.trainerlink.app.R;
import com.trainerlink.app.activities.MainActivity;
import com.trainerlink.app.adapters.ClientWorkoutAdapter;
import com.trainerlink.app.databinding.FragmentClientDetailBinding;
import com.trainerlink.app.firebase.AuthManager;
import com.trainerlink.app.firebase.UserRepository;
import com.trainerlink.app.firebase.WorkoutRepository;
import com.trainerlink.app.room.entities.ExerciseEntity;
import com.trainerlink.app.room.entities.WorkoutEntity;
import com.trainerlink.app.utils.Constants;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ClientDetailFragment extends Fragment {

    private FragmentClientDetailBinding binding;
    private WorkoutRepository workoutRepository;
    private UserRepository userRepository;
    private ClientWorkoutAdapter adapter;
    private String clientId;
    private String currentTrainerId;
    private List<WorkoutEntity> currentWorkouts;
    private final Map<String, int[]> exerciseCounts = new HashMap<>();
    private final Set<String> observedWorkoutIds = new HashSet<>();
    private boolean exercisesSynced;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentClientDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            clientId = getArguments().getString(Constants.EXTRA_CLIENT_ID);
        }
        if (clientId == null) return;

        currentTrainerId = AuthManager.getInstance().getCurrentUserId();
        if (currentTrainerId == null) return;

        workoutRepository = new WorkoutRepository(requireActivity().getApplication());
        userRepository = new UserRepository(requireActivity().getApplication());

        adapter = new ClientWorkoutAdapter();
        binding.rvWorkouts.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvWorkouts.setAdapter(adapter);

        binding.btnBack.setOnClickListener(v -> goBack());

        binding.progressLoading.setVisibility(View.VISIBLE);

        observeClientInfo();
        observeWorkouts();

        workoutRepository.syncWorkoutsByTrainerId(currentTrainerId, () -> {
            if (binding != null) {
                binding.progressLoading.setVisibility(View.GONE);
            }
        });
    }

    private void observeClientInfo() {
        userRepository.getCachedUser(clientId).observe(getViewLifecycleOwner(), user -> {
            if (user == null || binding == null) return;

            String name = user.getName() != null ? user.getName() : "";
            binding.tvClientName.setText(name);
            binding.tvClientEmail.setText(user.getEmail() != null ? user.getEmail() : "");

            if (!name.isEmpty()) {
                binding.tvAvatarLetter.setText(String.valueOf(name.charAt(0)).toUpperCase());
            }

            if (user.getTrainerId() != null && user.getTrainerId().equals(currentTrainerId)) {
                binding.tvConnectionStatus.setVisibility(View.VISIBLE);
            }
        });
    }

    private void observeWorkouts() {
        workoutRepository.getWorkoutsByTrainerAndClient(currentTrainerId, clientId)
                .observe(getViewLifecycleOwner(), workouts -> {
                    if (workouts == null || binding == null) return;
                    currentWorkouts = workouts;

                    binding.tvWorkoutCount.setText(String.valueOf(workouts.size()));

                    if (workouts.isEmpty()) {
                        binding.rvWorkouts.setVisibility(View.GONE);
                        binding.layoutEmptyWorkouts.setVisibility(View.VISIBLE);
                    } else {
                        binding.rvWorkouts.setVisibility(View.VISIBLE);
                        binding.layoutEmptyWorkouts.setVisibility(View.GONE);
                    }

                    for (WorkoutEntity w : workouts) {
                        if (!observedWorkoutIds.contains(w.getId())) {
                            observedWorkoutIds.add(w.getId());
                            observeExercisesForWorkout(w.getId());
                        }
                    }

                    if (!exercisesSynced) {
                        exercisesSynced = true;
                        for (WorkoutEntity w : workouts) {
                            workoutRepository.syncExercisesByWorkoutId(w.getId());
                        }
                    }

                    updateAdapterData();
                });
    }

    private void observeExercisesForWorkout(String workoutId) {
        workoutRepository.getExercisesByWorkoutId(workoutId)
                .observe(getViewLifecycleOwner(), exercises -> {
                    if (exercises == null) return;
                    int total = exercises.size();
                    int completed = 0;
                    for (ExerciseEntity e : exercises) {
                        if (e.isCompleted()) completed++;
                    }
                    exerciseCounts.put(workoutId, new int[]{total, completed});
                    updateAdapterData();
                });
    }

    private void updateAdapterData() {
        if (currentWorkouts == null || binding == null) return;

        List<ClientWorkoutAdapter.WorkoutProgress> items = new ArrayList<>();
        int totalExercises = 0;
        int completedExercises = 0;

        for (WorkoutEntity w : currentWorkouts) {
            int[] counts = exerciseCounts.get(w.getId());
            int total = counts != null ? counts[0] : 0;
            int done = counts != null ? counts[1] : 0;
            items.add(new ClientWorkoutAdapter.WorkoutProgress(w.getId(), w.getName(), total, done));
            totalExercises += total;
            completedExercises += done;
        }

        adapter.setWorkouts(items);
        binding.tvExerciseProgress.setText(
                getString(R.string.exercise_progress_format, completedExercises, totalExercises));
    }

    private void goBack() {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).navigateToFragment(new ClientListFragment());
            ((MainActivity) getActivity()).selectBottomNavItem(R.id.nav_clients);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

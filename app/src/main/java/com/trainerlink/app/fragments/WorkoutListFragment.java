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
import com.trainerlink.app.adapters.WorkoutAdapter;
import com.trainerlink.app.databinding.FragmentWorkoutListBinding;
import com.trainerlink.app.firebase.AuthManager;
import com.trainerlink.app.firebase.UserRepository;
import com.trainerlink.app.firebase.WorkoutRepository;
import com.trainerlink.app.models.Workout;
import com.trainerlink.app.room.entities.WorkoutEntity;
import com.trainerlink.app.utils.Constants;

import java.util.ArrayList;
import java.util.List;

public class WorkoutListFragment extends Fragment {

    private FragmentWorkoutListBinding binding;
    private WorkoutAdapter adapter;
    private WorkoutRepository workoutRepository;
    private UserRepository userRepository;
    private String currentUserId;
    private String userRole;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentWorkoutListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        currentUserId = AuthManager.getInstance().getCurrentUserId();
        if (currentUserId == null) return;

        workoutRepository = new WorkoutRepository(requireActivity().getApplication());
        userRepository = new UserRepository(requireActivity().getApplication());

        binding.progressLoading.setVisibility(View.VISIBLE);

        adapter = new WorkoutAdapter(workout -> {
            WorkoutDetailFragment fragment = new WorkoutDetailFragment();
            Bundle args = new Bundle();
            args.putString(Constants.EXTRA_WORKOUT_ID, workout.getId());
            fragment.setArguments(args);
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToFragment(fragment);
            }
        });

        binding.rvWorkouts.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvWorkouts.setAdapter(adapter);

        userRepository.getCachedUser(currentUserId).observe(getViewLifecycleOwner(), user -> {
            if (user == null || user.getRole() == null) return;
            if (userRole != null) return;
            userRole = user.getRole();
            setupForRole();
        });

        binding.swipeRefresh.setColorSchemeResources(R.color.primary);
        binding.swipeRefresh.setOnRefreshListener(this::refreshData);

        binding.fabCreateWorkout.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToFragment(new CreateWorkoutFragment());
            }
        });
    }

    private void setupForRole() {
        if (Constants.ROLE_TRAINER.equals(userRole)) {
            binding.fabCreateWorkout.setVisibility(View.VISIBLE);
            binding.tvEmptyMessage.setText(R.string.empty_workouts_trainer);
            observeTrainerWorkouts();
        } else {
            binding.fabCreateWorkout.setVisibility(View.GONE);
            binding.tvEmptyMessage.setText(R.string.empty_workouts_client);
            observeClientWorkouts();
        }
        syncData();
    }

    private void observeTrainerWorkouts() {
        workoutRepository.getWorkoutsByTrainerId(currentUserId).observe(getViewLifecycleOwner(), this::updateList);
    }

    private void observeClientWorkouts() {
        workoutRepository.getWorkoutsByClientId(currentUserId).observe(getViewLifecycleOwner(), this::updateList);
    }

    private void updateList(List<WorkoutEntity> entities) {
        if (entities == null) return;
        List<Workout> workouts = new ArrayList<>();
        for (WorkoutEntity e : entities) {
            workouts.add(new Workout(
                    e.getId(), e.getName(), e.getNotes(),
                    e.getTrainerId(), e.getClientId(), e.getCreatedAt()));
        }
        adapter.setWorkouts(workouts);
        if (workouts.isEmpty()) {
            binding.rvWorkouts.setVisibility(View.GONE);
            binding.layoutEmptyWorkouts.setVisibility(View.VISIBLE);
        } else {
            binding.rvWorkouts.setVisibility(View.VISIBLE);
            binding.layoutEmptyWorkouts.setVisibility(View.GONE);
        }
    }

    private void syncData() {
        if (Constants.ROLE_TRAINER.equals(userRole)) {
            workoutRepository.syncWorkoutsByTrainerId(currentUserId, () -> {
                if (binding != null) {
                    binding.progressLoading.setVisibility(View.GONE);
                }
            });
        } else {
            workoutRepository.syncWorkoutsByClientId(currentUserId, () -> {
                if (binding != null) {
                    binding.progressLoading.setVisibility(View.GONE);
                }
            });
        }
    }

    private void refreshData() {
        if (Constants.ROLE_TRAINER.equals(userRole)) {
            workoutRepository.syncWorkoutsByTrainerId(currentUserId, () -> {
                if (binding != null) {
                    binding.swipeRefresh.setRefreshing(false);
                }
            });
        } else {
            workoutRepository.syncWorkoutsByClientId(currentUserId, () -> {
                if (binding != null) {
                    binding.swipeRefresh.setRefreshing(false);
                }
            });
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

package com.trainerlink.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.trainerlink.app.R;
import com.trainerlink.app.activities.MainActivity;
import com.trainerlink.app.databinding.FragmentTrainerDashboardBinding;
import com.trainerlink.app.firebase.AuthManager;
import com.trainerlink.app.firebase.UserRepository;
import com.trainerlink.app.firebase.WorkoutRepository;

public class TrainerDashboardFragment extends Fragment {

    private FragmentTrainerDashboardBinding binding;
    private int pendingSyncs = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentTrainerDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String currentUserId = AuthManager.getInstance().getCurrentUserId();
        if (currentUserId == null) return;

        UserRepository userRepository = new UserRepository(requireActivity().getApplication());
        WorkoutRepository workoutRepository = new WorkoutRepository(requireActivity().getApplication());

        binding.progressLoading.setVisibility(View.VISIBLE);

        pendingSyncs = 2;
        userRepository.syncClientsByTrainerId(currentUserId, this::onSyncDone);
        workoutRepository.syncWorkoutsByTrainerId(currentUserId, this::onSyncDone);

        userRepository.getCachedUser(currentUserId).observe(getViewLifecycleOwner(), user -> {
            if (user != null && user.getName() != null) {
                binding.tvTrainerName.setText(user.getName());
            }
        });

        userRepository.getCachedClientsByTrainerId(currentUserId).observe(getViewLifecycleOwner(), clients -> {
            if (clients != null) {
                binding.tvClientCount.setText(String.valueOf(clients.size()));
            }
        });

        workoutRepository.getWorkoutCountByTrainerId(currentUserId).observe(getViewLifecycleOwner(), count -> {
            if (count != null) {
                binding.tvWorkoutCount.setText(String.valueOf(count));
            }
        });

        binding.cardCreateWorkout.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToFragment(new CreateWorkoutFragment());
            }
        });

        binding.cardViewClients.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).selectBottomNavItem(R.id.nav_clients);
            }
        });
    }

    private void onSyncDone() {
        pendingSyncs--;
        if (pendingSyncs <= 0 && binding != null) {
            binding.progressLoading.setVisibility(View.GONE);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

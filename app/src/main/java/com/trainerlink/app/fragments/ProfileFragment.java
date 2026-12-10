package com.trainerlink.app.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.trainerlink.app.R;
import com.trainerlink.app.activities.LoginActivity;
import com.trainerlink.app.activities.MainActivity;
import com.trainerlink.app.databinding.FragmentProfileBinding;
import com.trainerlink.app.firebase.AuthManager;
import com.trainerlink.app.firebase.FirestoreManager;
import com.trainerlink.app.firebase.UserRepository;
import com.trainerlink.app.room.AppDatabase;
import com.trainerlink.app.utils.Constants;

import java.util.concurrent.Executors;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private UserRepository userRepository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String currentUserId = AuthManager.getInstance().getCurrentUserId();
        if (currentUserId == null) return;

        userRepository = new UserRepository(requireActivity().getApplication());

        binding.progressLoading.setVisibility(View.VISIBLE);

        userRepository.syncCurrentUser(() -> {
            if (binding != null) {
                binding.progressLoading.setVisibility(View.GONE);
            }
        });

        userRepository.getCachedUser(currentUserId).observe(getViewLifecycleOwner(), user -> {
            if (user == null || binding == null) return;

            String name = user.getName() != null ? user.getName() : "";
            String email = user.getEmail() != null ? user.getEmail() : "";
            String role = user.getRole() != null ? user.getRole() : "";

            if (!name.isEmpty()) {
                binding.tvAvatarLetter.setText(String.valueOf(name.charAt(0)).toUpperCase());
            }
            binding.tvName.setText(name);
            binding.tvEmail.setText(email);
            binding.tvProfileName.setText(name);
            binding.tvProfileEmail.setText(email);

            if (Constants.ROLE_TRAINER.equals(role)) {
                binding.tvRoleBadge.setText(R.string.role_trainer);
                binding.tvRoleBadge.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary));
                binding.tvRoleBadge.getBackground().setTint(ContextCompat.getColor(requireContext(), R.color.primary_light));

                binding.dividerInviteCode.setVisibility(View.VISIBLE);
                binding.rowInviteCode.setVisibility(View.VISIBLE);
                String code = user.getTrainerCode() != null ? user.getTrainerCode() : "";
                binding.tvInviteCode.setText(code);
            } else {
                binding.tvRoleBadge.setText(R.string.role_client);
                binding.tvRoleBadge.setTextColor(ContextCompat.getColor(requireContext(), R.color.accent));
                binding.tvRoleBadge.getBackground().setTint(ContextCompat.getColor(requireContext(), R.color.accent_light));

                if (user.getTrainerId() != null && !user.getTrainerId().isEmpty()) {
                    binding.dividerTrainer.setVisibility(View.VISIBLE);
                    binding.rowTrainer.setVisibility(View.VISIBLE);
                    loadTrainerName(user.getTrainerId());
                }
            }
        });

        binding.cardSettings.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToFragment(new SettingsFragment());
            }
        });

        binding.btnLogout.setOnClickListener(v -> showLogoutDialog());
    }

    private void loadTrainerName(String trainerId) {
        FirestoreManager.getInstance().getUser(trainerId,
                doc -> {
                    if (doc.exists() && binding != null) {
                        String trainerName = doc.getString(Constants.FIELD_NAME);
                        binding.tvTrainerName.setText(trainerName != null ? trainerName : "");
                    }
                },
                e -> {});
    }

    private void showLogoutDialog() {
        new MaterialAlertDialogBuilder(requireContext(), R.style.RoundedDialogStyle)
                .setTitle(R.string.log_out)
                .setMessage(R.string.log_out_confirm)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.log_out, (dialog, which) -> performLogout())
                .show();
    }

    private void performLogout() {
        AppDatabase db = AppDatabase.getInstance(requireContext());
        Executors.newSingleThreadExecutor().execute(() -> {
            db.userDao().deleteAllUsers();
            db.workoutDao().deleteAllWorkouts();
            db.exerciseDao().deleteAllExercises();
            new Handler(Looper.getMainLooper()).post(() -> {
                AuthManager.getInstance().logout();
                if (getActivity() == null) return;
                Intent intent = new Intent(requireContext(), LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                getActivity().finish();
            });
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

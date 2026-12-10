package com.trainerlink.app.fragments;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.trainerlink.app.R;
import com.trainerlink.app.activities.MainActivity;
import com.trainerlink.app.databinding.FragmentSettingsBinding;
import com.trainerlink.app.utils.Constants;

public class SettingsFragment extends Fragment {

    private FragmentSettingsBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SharedPreferences prefs = requireContext().getSharedPreferences(Constants.PREFS_NAME, 0);
        boolean notificationsEnabled = prefs.getBoolean(Constants.KEY_NOTIFICATIONS_ENABLED, true);

        binding.switchNotifications.setChecked(notificationsEnabled);
        binding.switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) ->
                prefs.edit().putBoolean(Constants.KEY_NOTIFICATIONS_ENABLED, isChecked).apply());

        binding.btnBack.setOnClickListener(v -> goBack());

        binding.rowAbout.setOnClickListener(v -> showAboutDialog());
    }

    private void showAboutDialog() {
        new MaterialAlertDialogBuilder(requireContext(), R.style.RoundedDialogStyle)
                .setTitle(R.string.app_name)
                .setMessage(R.string.about_message)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private void goBack() {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).navigateToFragment(new ProfileFragment());
            ((MainActivity) getActivity()).selectBottomNavItem(R.id.nav_profile);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

package com.trainerlink.app.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.fragment.app.Fragment;

import com.trainerlink.app.R;
import com.trainerlink.app.databinding.ActivityMainBinding;
import com.trainerlink.app.firebase.AuthManager;
import com.trainerlink.app.firebase.UserRepository;
import com.trainerlink.app.fragments.ClientDashboardFragment;
import com.trainerlink.app.fragments.ClientListFragment;
import com.trainerlink.app.fragments.ProfileFragment;
import com.trainerlink.app.fragments.TrainerDashboardFragment;
import com.trainerlink.app.fragments.WorkoutListFragment;
import com.trainerlink.app.utils.Constants;
import com.trainerlink.app.utils.NotificationHelper;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private String userRole;
    private ActivityResultLauncher<String> notificationPermissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        getWindow().setStatusBarColor(android.graphics.Color.parseColor("#121212"));
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(false);

        notificationPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(), granted -> {});

        AuthManager authManager = AuthManager.getInstance();
        if (!authManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        new NotificationHelper(this).createNotificationChannel();
        requestNotificationPermission();

        binding.fragmentContainer.setVisibility(View.GONE);
        binding.divider.setVisibility(View.GONE);
        binding.bottomNavigation.setVisibility(View.GONE);
        binding.progressLoading.setVisibility(View.VISIBLE);

        UserRepository userRepository = new UserRepository(getApplication());
        String currentUserId = authManager.getCurrentUserId();

        userRepository.getCachedUser(currentUserId).observe(this, userEntity -> {
            if (userEntity != null && userEntity.getRole() != null && userRole == null) {
                userRole = userEntity.getRole();
                setupBottomNavigation();
                loadDefaultFragment();
                binding.progressLoading.setVisibility(View.GONE);
                binding.fragmentContainer.setVisibility(View.VISIBLE);
                binding.divider.setVisibility(View.VISIBLE);
                binding.bottomNavigation.setVisibility(View.VISIBLE);
            }
        });

        userRepository.syncCurrentUser();

        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_dashboard) {
                if (Constants.ROLE_TRAINER.equals(userRole)) {
                    switchFragment(new TrainerDashboardFragment());
                } else {
                    switchFragment(new ClientDashboardFragment());
                }
                return true;
            } else if (itemId == R.id.nav_workouts) {
                switchFragment(new WorkoutListFragment());
                return true;
            } else if (itemId == R.id.nav_clients) {
                switchFragment(new ClientListFragment());
                return true;
            } else if (itemId == R.id.nav_profile) {
                switchFragment(new ProfileFragment());
                return true;
            }
            return false;
        });
    }

    private void setupBottomNavigation() {
        if (Constants.ROLE_TRAINER.equals(userRole)) {
            binding.bottomNavigation.getMenu().clear();
            binding.bottomNavigation.inflateMenu(R.menu.bottom_nav_trainer);
        } else {
            binding.bottomNavigation.getMenu().clear();
            binding.bottomNavigation.inflateMenu(R.menu.bottom_nav_client);
        }
    }

    private void loadDefaultFragment() {
        if (Constants.ROLE_TRAINER.equals(userRole)) {
            switchFragment(new TrainerDashboardFragment());
        } else {
            switchFragment(new ClientDashboardFragment());
        }
    }

    private void switchFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    public void navigateToFragment(Fragment fragment) {
        switchFragment(fragment);
    }

    public void selectBottomNavItem(int itemId) {
        binding.bottomNavigation.setSelectedItemId(itemId);
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }
}

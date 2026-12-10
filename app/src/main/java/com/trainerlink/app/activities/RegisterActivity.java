package com.trainerlink.app.activities;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.trainerlink.app.R;
import com.trainerlink.app.databinding.ActivityRegisterBinding;
import com.trainerlink.app.firebase.AuthManager;
import com.trainerlink.app.firebase.FirestoreManager;
import com.trainerlink.app.models.User;
import com.trainerlink.app.utils.Constants;
import com.trainerlink.app.utils.ValidationUtils;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private String selectedRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        getWindow().setStatusBarColor(android.graphics.Color.parseColor("#121212"));
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(false);

        binding.toggleRole.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (checkedId == R.id.btnTrainer) {
                updateToggleButton(binding.btnTrainer, isChecked);
                if (isChecked) {
                    selectedRole = Constants.ROLE_TRAINER;
                } else if (Constants.ROLE_TRAINER.equals(selectedRole)) {
                    selectedRole = null;
                }
            } else if (checkedId == R.id.btnClient) {
                updateToggleButton(binding.btnClient, isChecked);
                if (isChecked) {
                    selectedRole = Constants.ROLE_CLIENT;
                } else if (Constants.ROLE_CLIENT.equals(selectedRole)) {
                    selectedRole = null;
                }
            }
        });

        binding.btnCreateAccount.setOnClickListener(v -> attemptRegister());
        binding.tvSignIn.setOnClickListener(v -> {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });
    }

    private void attemptRegister() {
        String name = binding.etName.getText().toString().trim();
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();
        String confirmPassword = binding.etConfirmPassword.getText().toString().trim();

        binding.tilName.setError(ValidationUtils.getNameError(name));
        binding.tilEmail.setError(ValidationUtils.getEmailError(email));
        binding.tilPassword.setError(ValidationUtils.getPasswordError(password));
        binding.tilConfirmPassword.setError(ValidationUtils.getPasswordMatchError(password, confirmPassword));

        boolean valid = ValidationUtils.isValidName(name)
                && ValidationUtils.isValidEmail(email)
                && ValidationUtils.isValidPassword(password)
                && ValidationUtils.doPasswordsMatch(password, confirmPassword);

        if (!valid) return;

        if (selectedRole == null) {
            Toast.makeText(this, R.string.select_role, Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);

        AuthManager.getInstance().register(email, password, task -> {
            if (task.isSuccessful() && task.getResult().getUser() != null) {
                String uid = task.getResult().getUser().getUid();
                User user = new User(uid, email, name, selectedRole, null, null);
                if (Constants.ROLE_TRAINER.equals(selectedRole)) {
                    user.setTrainerCode(FirestoreManager.getInstance().generateInviteCode());
                }
                FirestoreManager.getInstance().saveUser(user, saveTask -> {
                    if (saveTask.isSuccessful()) {
                        startActivity(new Intent(this, MainActivity.class));
                        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                        finish();
                    } else {
                        setLoading(false);
                        Snackbar.make(binding.getRoot(), "Failed to save account. Please try again.", Snackbar.LENGTH_LONG).show();
                    }
                });
            } else {
                setLoading(false);
                Snackbar.make(binding.getRoot(), "Registration failed. Please try again.", Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        binding.btnCreateAccount.setEnabled(!loading);
        binding.btnCreateAccount.setText(loading ? "" : getString(R.string.create_account));
        binding.progressCreateAccount.setVisibility(loading ? View.VISIBLE : View.GONE);
    }

    private void updateToggleButton(MaterialButton button, boolean selected) {
        if (selected) {
            button.setBackgroundTintList(ColorStateList.valueOf(getColor(R.color.primary)));
            button.setTextColor(android.graphics.Color.parseColor("#121212"));
            button.setIconTint(ColorStateList.valueOf(android.graphics.Color.parseColor("#121212")));
        } else {
            button.setBackgroundTintList(ColorStateList.valueOf(getColor(android.R.color.transparent)));
            button.setTextColor(getColor(R.color.primary));
            button.setIconTint(ColorStateList.valueOf(getColor(R.color.primary)));
        }
    }
}

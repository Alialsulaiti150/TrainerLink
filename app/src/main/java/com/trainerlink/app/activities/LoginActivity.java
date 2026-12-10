package com.trainerlink.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.trainerlink.app.R;
import com.trainerlink.app.databinding.ActivityLoginBinding;
import com.trainerlink.app.firebase.AuthManager;
import com.trainerlink.app.utils.ValidationUtils;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        getWindow().setStatusBarColor(android.graphics.Color.parseColor("#121212"));
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(false);

        binding.btnSignIn.setOnClickListener(v -> attemptLogin());
        binding.tvForgotPassword.setOnClickListener(v -> showForgotPasswordDialog());
        binding.tvSignUp.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
    }

    private void attemptLogin() {
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        binding.tilEmail.setError(ValidationUtils.getEmailError(email));
        binding.tilPassword.setError(ValidationUtils.getPasswordError(password));

        if (!ValidationUtils.isValidEmail(email) || !ValidationUtils.isValidPassword(password)) {
            return;
        }

        setLoading(true);

        AuthManager.getInstance().login(email, password, task -> {
            if (task.isSuccessful()) {
                startActivity(new Intent(this, MainActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
            } else {
                setLoading(false);
                Snackbar.make(binding.getRoot(), "Login failed. Please check your credentials.", Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        binding.btnSignIn.setEnabled(!loading);
        binding.btnSignIn.setText(loading ? "" : getString(R.string.sign_in));
        binding.progressSignIn.setVisibility(loading ? View.VISIBLE : View.GONE);
    }

    private void showForgotPasswordDialog() {
        TextInputLayout inputLayout = new TextInputLayout(this, null,
                com.google.android.material.R.attr.textInputOutlinedStyle);
        inputLayout.setHint(getString(R.string.hint_enter_email));
        TextInputEditText editText = new TextInputEditText(inputLayout.getContext());
        editText.setInputType(android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        inputLayout.addView(editText);

        FrameLayout container = new FrameLayout(this);
        int padding = (int) (24 * getResources().getDisplayMetrics().density);
        container.setPadding(padding, (int) (8 * getResources().getDisplayMetrics().density), padding, 0);
        container.addView(inputLayout);

        new MaterialAlertDialogBuilder(this, R.style.RoundedDialogStyle)
                .setTitle(R.string.reset_password)
                .setView(container)
                .setPositiveButton(R.string.send_reset_link, (dialog, which) -> {
                    String email = editText.getText() != null ? editText.getText().toString().trim() : "";
                    if (ValidationUtils.isValidEmail(email)) {
                        AuthManager.getInstance().sendPasswordResetEmail(email, task -> {
                            if (task.isSuccessful()) {
                                Snackbar.make(binding.getRoot(), "Reset link sent to your email", Snackbar.LENGTH_LONG).show();
                            } else {
                                Snackbar.make(binding.getRoot(), "Failed to send reset link", Snackbar.LENGTH_LONG).show();
                            }
                        });
                    } else {
                        Snackbar.make(binding.getRoot(), "Enter a valid email address", Snackbar.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}

package com.trainerlink.app.utils;

import android.util.Patterns;

public final class ValidationUtils {

    private ValidationUtils() {
    }

    public static boolean isValidEmail(String email) {
        return email != null && !email.isEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= Constants.MIN_PASSWORD_LENGTH;
    }

    public static boolean doPasswordsMatch(String password, String confirmPassword) {
        return password != null && confirmPassword != null && password.equals(confirmPassword);
    }

    public static boolean isValidName(String name) {
        return name != null && !name.trim().isEmpty();
    }

    public static boolean isValidWorkoutName(String name) {
        return name != null && !name.trim().isEmpty();
    }

    public static boolean isValidExerciseInput(String name, String sets, String reps, String weight) {
        if (name == null || name.trim().isEmpty()) return false;
        try {
            int s = Integer.parseInt(sets);
            int r = Integer.parseInt(reps);
            double w = Double.parseDouble(weight);
            return s > 0 && r > 0 && w > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static String getEmailError(String email) {
        return isValidEmail(email) ? null : "Enter a valid email address";
    }

    public static String getPasswordError(String password) {
        return isValidPassword(password) ? null : "Password must be at least 6 characters";
    }

    public static String getPasswordMatchError(String password, String confirmPassword) {
        return doPasswordsMatch(password, confirmPassword) ? null : "Passwords do not match";
    }

    public static String getNameError(String name) {
        return isValidName(name) ? null : "Name cannot be empty";
    }
}

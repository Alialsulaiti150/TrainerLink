package com.trainerlink.app.utils;

public final class Constants {

    private Constants() {
    }

    public static final String COLLECTION_USERS = "users";
    public static final String COLLECTION_WORKOUTS = "workouts";
    public static final String COLLECTION_EXERCISES = "exercises";

    public static final String FIELD_UID = "uid";
    public static final String FIELD_EMAIL = "email";
    public static final String FIELD_NAME = "name";
    public static final String FIELD_ROLE = "role";
    public static final String FIELD_TRAINER_CODE = "trainerCode";
    public static final String FIELD_TRAINER_ID = "trainerId";

    public static final String FIELD_ID = "id";
    public static final String FIELD_WORKOUT_NAME = "name";
    public static final String FIELD_NOTES = "notes";
    public static final String FIELD_WORKOUT_TRAINER_ID = "trainerId";
    public static final String FIELD_CLIENT_ID = "clientId";
    public static final String FIELD_CREATED_AT = "createdAt";

    public static final String FIELD_WORKOUT_ID = "workoutId";
    public static final String FIELD_EXERCISE_NAME = "name";
    public static final String FIELD_SETS = "sets";
    public static final String FIELD_REPS = "reps";
    public static final String FIELD_WEIGHT = "weight";
    public static final String FIELD_COMPLETED = "completed";

    public static final String ROLE_TRAINER = "trainer";
    public static final String ROLE_CLIENT = "client";

    public static final int INVITE_CODE_LENGTH = 6;
    public static final int MIN_PASSWORD_LENGTH = 6;

    public static final String PREFS_NAME = "trainerlink_prefs";
    public static final String KEY_NOTIFICATIONS_ENABLED = "notifications_enabled";

    public static final String NOTIFICATION_CHANNEL_ID = "workouts_channel";
    public static final String NOTIFICATION_CHANNEL_NAME = "Workout updates";
    public static final int NOTIFICATION_ID_WORKOUTS = 1001;
    public static final String KEY_NOTIFIED_WORKOUT_IDS_PREFIX = "notified_workout_ids_";

    public static final String EXTRA_WORKOUT_ID = "extra_workout_id";
    public static final String EXTRA_CLIENT_ID = "extra_client_id";
}

package com.trainerlink.app.utils;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.trainerlink.app.R;
import com.trainerlink.app.activities.MainActivity;
import com.trainerlink.app.room.entities.WorkoutEntity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class NotificationHelper {

    private final Context context;

    public NotificationHelper(Context context) {
        this.context = context.getApplicationContext();
    }

    public void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    Constants.NOTIFICATION_CHANNEL_ID,
                    Constants.NOTIFICATION_CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Notifications for new workout assignments");
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    public void notifyNewWorkouts(String userId, List<WorkoutEntity> syncedWorkouts) {
        if (syncedWorkouts == null || syncedWorkouts.isEmpty()) return;

        SharedPreferences prefs = context.getSharedPreferences(Constants.PREFS_NAME, 0);
        boolean notificationsEnabled = prefs.getBoolean(Constants.KEY_NOTIFICATIONS_ENABLED, true);

        if (!notificationsEnabled) {
            markAllAsNotified(userId, syncedWorkouts);
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                markAllAsNotified(userId, syncedWorkouts);
                return;
            }
        }

        Set<String> notifiedIds = getNotifiedWorkoutIds(userId);
        List<WorkoutEntity> newWorkouts = new ArrayList<>();
        for (WorkoutEntity w : syncedWorkouts) {
            if (w.getId() != null && !notifiedIds.contains(w.getId())) {
                newWorkouts.add(w);
            }
        }

        if (newWorkouts.size() == 1) {
            postNotification(
                    context.getString(R.string.new_workout_assigned),
                    newWorkouts.get(0).getName());
        } else if (newWorkouts.size() > 1) {
            postNotification(
                    context.getString(R.string.new_workouts_assigned),
                    context.getString(R.string.new_workouts_count, newWorkouts.size()));
        }

        markAllAsNotified(userId, syncedWorkouts);
    }

    private void postNotification(String title, String text) {
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, intent, PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, Constants.NOTIFICATION_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(text)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        NotificationManagerCompat.from(context).notify(
                Constants.NOTIFICATION_ID_WORKOUTS, builder.build());
    }

    private Set<String> getNotifiedWorkoutIds(String userId) {
        SharedPreferences prefs = context.getSharedPreferences(Constants.PREFS_NAME, 0);
        Set<String> stored = prefs.getStringSet(
                Constants.KEY_NOTIFIED_WORKOUT_IDS_PREFIX + userId, null);
        return stored != null ? new HashSet<>(stored) : new HashSet<>();
    }

    private void markAllAsNotified(String userId, List<WorkoutEntity> workouts) {
        SharedPreferences prefs = context.getSharedPreferences(Constants.PREFS_NAME, 0);
        String key = Constants.KEY_NOTIFIED_WORKOUT_IDS_PREFIX + userId;
        Set<String> existing = getNotifiedWorkoutIds(userId);
        for (WorkoutEntity w : workouts) {
            if (w.getId() != null) {
                existing.add(w.getId());
            }
        }
        prefs.edit().putStringSet(key, existing).apply();
    }
}

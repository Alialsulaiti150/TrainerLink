package com.trainerlink.app.firebase;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.trainerlink.app.models.Exercise;
import com.trainerlink.app.models.User;
import com.trainerlink.app.models.Workout;
import com.trainerlink.app.utils.Constants;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class FirestoreManager {

    private static volatile FirestoreManager instance;
    private final FirebaseFirestore db;

    private FirestoreManager() {
        db = FirebaseFirestore.getInstance();
    }

    public static FirestoreManager getInstance() {
        if (instance == null) {
            synchronized (FirestoreManager.class) {
                if (instance == null) {
                    instance = new FirestoreManager();
                }
            }
        }
        return instance;
    }

    public void saveUser(User user, OnCompleteListener<Void> listener) {
        Map<String, Object> data = new HashMap<>();
        data.put(Constants.FIELD_UID, user.getUid());
        data.put(Constants.FIELD_EMAIL, user.getEmail());
        data.put(Constants.FIELD_NAME, user.getName());
        data.put(Constants.FIELD_ROLE, user.getRole());
        data.put(Constants.FIELD_TRAINER_CODE, user.getTrainerCode());
        data.put(Constants.FIELD_TRAINER_ID, user.getTrainerId());
        db.collection(Constants.COLLECTION_USERS)
                .document(user.getUid())
                .set(data)
                .addOnCompleteListener(listener);
    }

    public void getUser(String uid, OnSuccessListener<DocumentSnapshot> onSuccess, OnFailureListener onFailure) {
        db.collection(Constants.COLLECTION_USERS)
                .document(uid)
                .get()
                .addOnSuccessListener(onSuccess)
                .addOnFailureListener(onFailure);
    }

    public void updateUserField(String uid, String field, Object value, OnCompleteListener<Void> listener) {
        db.collection(Constants.COLLECTION_USERS)
                .document(uid)
                .update(field, value)
                .addOnCompleteListener(listener);
    }

    public void getClientsByTrainerId(String trainerId, OnSuccessListener<QuerySnapshot> onSuccess, OnFailureListener onFailure) {
        db.collection(Constants.COLLECTION_USERS)
                .whereEqualTo(Constants.FIELD_TRAINER_ID, trainerId)
                .get()
                .addOnSuccessListener(onSuccess)
                .addOnFailureListener(onFailure);
    }

    public void getTrainerByCode(String code, OnSuccessListener<QuerySnapshot> onSuccess, OnFailureListener onFailure) {
        db.collection(Constants.COLLECTION_USERS)
                .whereEqualTo(Constants.FIELD_TRAINER_CODE, code)
                .limit(1)
                .get()
                .addOnSuccessListener(onSuccess)
                .addOnFailureListener(onFailure);
    }

    public void saveWorkout(Workout workout, OnCompleteListener<Void> listener) {
        Map<String, Object> data = new HashMap<>();
        data.put(Constants.FIELD_ID, workout.getId());
        data.put(Constants.FIELD_WORKOUT_NAME, workout.getName());
        data.put(Constants.FIELD_NOTES, workout.getNotes());
        data.put(Constants.FIELD_WORKOUT_TRAINER_ID, workout.getTrainerId());
        data.put(Constants.FIELD_CLIENT_ID, workout.getClientId());
        data.put(Constants.FIELD_CREATED_AT, workout.getCreatedAt());
        db.collection(Constants.COLLECTION_WORKOUTS)
                .document(workout.getId())
                .set(data)
                .addOnCompleteListener(listener);
    }

    public void getWorkoutsByTrainerId(String trainerId, OnSuccessListener<QuerySnapshot> onSuccess, OnFailureListener onFailure) {
        db.collection(Constants.COLLECTION_WORKOUTS)
                .whereEqualTo(Constants.FIELD_WORKOUT_TRAINER_ID, trainerId)
                .get()
                .addOnSuccessListener(onSuccess)
                .addOnFailureListener(onFailure);
    }

    public void getWorkoutsByClientId(String clientId, OnSuccessListener<QuerySnapshot> onSuccess, OnFailureListener onFailure) {
        db.collection(Constants.COLLECTION_WORKOUTS)
                .whereEqualTo(Constants.FIELD_CLIENT_ID, clientId)
                .get()
                .addOnSuccessListener(onSuccess)
                .addOnFailureListener(onFailure);
    }

    public void getWorkoutById(String workoutId, OnSuccessListener<DocumentSnapshot> onSuccess, OnFailureListener onFailure) {
        db.collection(Constants.COLLECTION_WORKOUTS)
                .document(workoutId)
                .get()
                .addOnSuccessListener(onSuccess)
                .addOnFailureListener(onFailure);
    }

    public void updateWorkout(String workoutId, Map<String, Object> updates, OnCompleteListener<Void> listener) {
        db.collection(Constants.COLLECTION_WORKOUTS)
                .document(workoutId)
                .update(updates)
                .addOnCompleteListener(listener);
    }

    public void deleteWorkout(String workoutId, OnCompleteListener<Void> listener) {
        db.collection(Constants.COLLECTION_WORKOUTS)
                .document(workoutId)
                .delete()
                .addOnCompleteListener(listener);
    }

    public void saveExercise(String workoutId, Exercise exercise, OnCompleteListener<Void> listener) {
        Map<String, Object> data = new HashMap<>();
        data.put(Constants.FIELD_ID, exercise.getId());
        data.put(Constants.FIELD_EXERCISE_NAME, exercise.getName());
        data.put(Constants.FIELD_SETS, exercise.getSets());
        data.put(Constants.FIELD_REPS, exercise.getReps());
        data.put(Constants.FIELD_WEIGHT, exercise.getWeight());
        data.put(Constants.FIELD_COMPLETED, exercise.isCompleted());
        db.collection(Constants.COLLECTION_WORKOUTS)
                .document(workoutId)
                .collection(Constants.COLLECTION_EXERCISES)
                .document(exercise.getId())
                .set(data)
                .addOnCompleteListener(listener);
    }

    public void getExercisesByWorkoutId(String workoutId, OnSuccessListener<QuerySnapshot> onSuccess, OnFailureListener onFailure) {
        db.collection(Constants.COLLECTION_WORKOUTS)
                .document(workoutId)
                .collection(Constants.COLLECTION_EXERCISES)
                .get()
                .addOnSuccessListener(onSuccess)
                .addOnFailureListener(onFailure);
    }

    public void updateExercise(String workoutId, String exerciseId, Map<String, Object> updates, OnCompleteListener<Void> listener) {
        db.collection(Constants.COLLECTION_WORKOUTS)
                .document(workoutId)
                .collection(Constants.COLLECTION_EXERCISES)
                .document(exerciseId)
                .update(updates)
                .addOnCompleteListener(listener);
    }

    public void deleteExercisesByWorkoutId(String workoutId, OnCompleteListener<Void> listener) {
        db.collection(Constants.COLLECTION_WORKOUTS)
                .document(workoutId)
                .collection(Constants.COLLECTION_EXERCISES)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        doc.getReference().delete();
                    }
                    listener.onComplete(null);
                })
                .addOnFailureListener(e -> listener.onComplete(null));
    }

    public String generateInviteCode() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < Constants.INVITE_CODE_LENGTH; i++) {
            code.append(chars.charAt(random.nextInt(chars.length())));
        }
        return code.toString();
    }
}

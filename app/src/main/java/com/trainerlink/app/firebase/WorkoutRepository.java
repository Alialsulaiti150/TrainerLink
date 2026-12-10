package com.trainerlink.app.firebase;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.lifecycle.LiveData;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.TaskCompletionSource;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentSnapshot;
import com.trainerlink.app.models.Exercise;
import com.trainerlink.app.models.Workout;
import com.trainerlink.app.room.AppDatabase;
import com.trainerlink.app.room.dao.ExerciseDao;
import com.trainerlink.app.room.dao.WorkoutDao;
import com.trainerlink.app.room.entities.ExerciseEntity;
import com.trainerlink.app.room.entities.WorkoutEntity;
import com.trainerlink.app.utils.Constants;
import com.trainerlink.app.utils.NotificationHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class WorkoutRepository {

    private static final String TAG = "TrainerLinkSync";

    private final WorkoutDao workoutDao;
    private final ExerciseDao exerciseDao;
    private final FirestoreManager firestoreManager;
    private final ExecutorService executor;
    private final NotificationHelper notificationHelper;
    private final Handler mainHandler;

    public WorkoutRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        workoutDao = db.workoutDao();
        exerciseDao = db.exerciseDao();
        firestoreManager = FirestoreManager.getInstance();
        executor = Executors.newSingleThreadExecutor();
        notificationHelper = new NotificationHelper(application);
        mainHandler = new Handler(Looper.getMainLooper());
    }

    public LiveData<List<WorkoutEntity>> getWorkoutsByTrainerId(String trainerId) {
        return workoutDao.getWorkoutsByTrainerId(trainerId);
    }

    public LiveData<List<WorkoutEntity>> getWorkoutsByClientId(String clientId) {
        return workoutDao.getWorkoutsByClientId(clientId);
    }

    public LiveData<WorkoutEntity> getWorkoutById(String workoutId) {
        return workoutDao.getWorkoutById(workoutId);
    }

    public LiveData<List<ExerciseEntity>> getExercisesByWorkoutId(String workoutId) {
        return exerciseDao.getExercisesByWorkoutId(workoutId);
    }

    public LiveData<Integer> getWorkoutCountByTrainerId(String trainerId) {
        return workoutDao.getWorkoutCountByTrainerId(trainerId);
    }

    public LiveData<List<WorkoutEntity>> getWorkoutsByTrainerAndClient(String trainerId, String clientId) {
        return workoutDao.getWorkoutsByTrainerAndClient(trainerId, clientId);
    }

    public LiveData<Integer> getCompletedExerciseCountByClientId(String clientId) {
        return exerciseDao.getCompletedExerciseCountByClientId(clientId);
    }

    public void syncWorkoutsByTrainerId(String trainerId) {
        syncWorkoutsByTrainerId(trainerId, null);
    }

    public void syncWorkoutsByTrainerId(String trainerId, OnSyncCompleteListener listener) {
        firestoreManager.getWorkoutsByTrainerId(trainerId,
                querySnapshot -> {
                    List<WorkoutEntity> entities = new ArrayList<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        entities.add(documentToWorkoutEntity(doc));
                    }
                    executor.execute(() -> {
                        try {
                            workoutDao.insertWorkouts(entities);
                        } catch (Exception e) {
                            Log.e(TAG, e.getMessage(), e);
                        }
                        if (listener != null) {
                            mainHandler.post(listener::onSyncComplete);
                        }
                    });
                },
                e -> {
                    Log.e(TAG, e.getMessage(), e);
                    if (listener != null) {
                        mainHandler.post(listener::onSyncComplete);
                    }
                });
    }

    public void syncWorkoutsByClientId(String clientId) {
        syncWorkoutsByClientId(clientId, null);
    }

    public void syncWorkoutsByClientId(String clientId, OnSyncCompleteListener listener) {
        firestoreManager.getWorkoutsByClientId(clientId,
                querySnapshot -> {
                    List<WorkoutEntity> entities = new ArrayList<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        entities.add(documentToWorkoutEntity(doc));
                    }
                    executor.execute(() -> {
                        try {
                            workoutDao.insertWorkouts(entities);
                            notificationHelper.notifyNewWorkouts(clientId, entities);
                        } catch (Exception e) {
                            Log.e(TAG, e.getMessage(), e);
                        }
                        if (listener != null) {
                            mainHandler.post(listener::onSyncComplete);
                        }
                    });
                },
                e -> {
                    Log.e(TAG, e.getMessage(), e);
                    if (listener != null) {
                        mainHandler.post(listener::onSyncComplete);
                    }
                });
    }

    public void syncExercisesByWorkoutId(String workoutId) {
        syncExercisesByWorkoutId(workoutId, null);
    }

    public void syncExercisesByWorkoutId(String workoutId, OnSyncCompleteListener listener) {
        firestoreManager.getExercisesByWorkoutId(workoutId,
                querySnapshot -> {
                    List<ExerciseEntity> entities = new ArrayList<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        entities.add(documentToExerciseEntity(doc, workoutId));
                    }
                    executor.execute(() -> {
                        try {
                            exerciseDao.insertExercises(entities);
                        } catch (Exception e) {
                            Log.e(TAG, e.getMessage(), e);
                        }
                        if (listener != null) {
                            mainHandler.post(listener::onSyncComplete);
                        }
                    });
                },
                e -> {
                    Log.e(TAG, e.getMessage(), e);
                    if (listener != null) {
                        mainHandler.post(listener::onSyncComplete);
                    }
                });
    }

    public void replaceExercisesInRoom(String workoutId, List<Exercise> exercises) {
        executor.execute(() -> {
            try {
                exerciseDao.deleteExercisesByWorkoutId(workoutId);
                List<ExerciseEntity> entities = new ArrayList<>();
                for (Exercise exercise : exercises) {
                    ExerciseEntity entity = new ExerciseEntity();
                    entity.setId(exercise.getId());
                    entity.setWorkoutId(exercise.getWorkoutId());
                    entity.setName(exercise.getName());
                    entity.setSets(exercise.getSets());
                    entity.setReps(exercise.getReps());
                    entity.setWeight(exercise.getWeight());
                    entity.setCompleted(exercise.isCompleted());
                    entities.add(entity);
                }
                exerciseDao.insertExercises(entities);
            } catch (Exception e) {
                Log.e(TAG, e.getMessage(), e);
            }
        });
    }

    public void saveWorkout(Workout workout, List<Exercise> exercises, OnCompleteListener<Void> listener) {
        firestoreManager.saveWorkout(workout, workoutTask -> {
            if (workoutTask.isSuccessful()) {
                List<Task<Void>> exerciseTasks = new ArrayList<>();
                for (Exercise exercise : exercises) {
                    TaskCompletionSource<Void> tcs = new TaskCompletionSource<>();
                    firestoreManager.saveExercise(workout.getId(), exercise, t -> {
                        if (t.isSuccessful()) {
                            tcs.setResult(null);
                        } else {
                            tcs.setException(t.getException() != null
                                    ? t.getException()
                                    : new RuntimeException("Exercise save failed"));
                        }
                    });
                    exerciseTasks.add(tcs.getTask());
                }
                Tasks.whenAll(exerciseTasks).addOnCompleteListener(allTask ->
                        executor.execute(() -> {
                            try {
                                WorkoutEntity workoutEntity = new WorkoutEntity();
                                workoutEntity.setId(workout.getId());
                                workoutEntity.setName(workout.getName());
                                workoutEntity.setNotes(workout.getNotes());
                                workoutEntity.setTrainerId(workout.getTrainerId());
                                workoutEntity.setClientId(workout.getClientId());
                                workoutEntity.setCreatedAt(workout.getCreatedAt());
                                workoutDao.insertWorkout(workoutEntity);
                                for (Exercise exercise : exercises) {
                                    ExerciseEntity exerciseEntity = new ExerciseEntity();
                                    exerciseEntity.setId(exercise.getId());
                                    exerciseEntity.setWorkoutId(exercise.getWorkoutId());
                                    exerciseEntity.setName(exercise.getName());
                                    exerciseEntity.setSets(exercise.getSets());
                                    exerciseEntity.setReps(exercise.getReps());
                                    exerciseEntity.setWeight(exercise.getWeight());
                                    exerciseEntity.setCompleted(exercise.isCompleted());
                                    exerciseDao.insertExercise(exerciseEntity);
                                }
                            } catch (Exception e) {
                                Log.e(TAG, e.getMessage(), e);
                            }
                            mainHandler.post(() -> listener.onComplete(allTask));
                        }));
            } else {
                listener.onComplete(workoutTask);
            }
        });
    }

    public void updateWorkout(String workoutId, Map<String, Object> updates, OnCompleteListener<Void> listener) {
        firestoreManager.updateWorkout(workoutId, updates, task -> {
            if (task.isSuccessful()) {
                firestoreManager.getWorkoutById(workoutId,
                        doc -> {
                            if (doc.exists()) {
                                WorkoutEntity entity = documentToWorkoutEntity(doc);
                                executor.execute(() -> {
                                    try {
                                        workoutDao.insertWorkout(entity);
                                    } catch (Exception e) {
                                        Log.e(TAG, e.getMessage(), e);
                                    }
                                    mainHandler.post(() -> listener.onComplete(task));
                                });
                            } else {
                                mainHandler.post(() -> listener.onComplete(task));
                            }
                        },
                        e -> {
                            Log.e(TAG, e.getMessage(), e);
                            mainHandler.post(() -> listener.onComplete(task));
                        });
            } else {
                listener.onComplete(task);
            }
        });
    }

    public void deleteWorkout(String workoutId, OnCompleteListener<Void> listener) {
        firestoreManager.deleteExercisesByWorkoutId(workoutId, t ->
                firestoreManager.deleteWorkout(workoutId, task -> {
                    if (task.isSuccessful()) {
                        executor.execute(() -> {
                            try {
                                exerciseDao.deleteExercisesByWorkoutId(workoutId);
                                workoutDao.deleteWorkoutById(workoutId);
                            } catch (Exception e) {
                                Log.e(TAG, e.getMessage(), e);
                            }
                            mainHandler.post(() -> listener.onComplete(task));
                        });
                    } else {
                        listener.onComplete(task);
                    }
                }));
    }

    public void updateExercise(String workoutId, String exerciseId, Map<String, Object> updates, OnCompleteListener<Void> listener) {
        firestoreManager.updateExercise(workoutId, exerciseId, updates, task -> {
            if (task.isSuccessful()) {
                executor.execute(() -> {
                    try {
                        Boolean completed = (Boolean) updates.get(Constants.FIELD_COMPLETED);
                        if (completed != null) {
                            exerciseDao.setExerciseCompleted(exerciseId, completed);
                        }
                    } catch (Exception e) {
                        Log.e(TAG, e.getMessage(), e);
                    }
                });
            }
            listener.onComplete(task);
        });
    }

    private WorkoutEntity documentToWorkoutEntity(DocumentSnapshot doc) {
        WorkoutEntity entity = new WorkoutEntity();
        entity.setId(doc.getString(Constants.FIELD_ID));
        entity.setName(doc.getString(Constants.FIELD_WORKOUT_NAME));
        entity.setNotes(doc.getString(Constants.FIELD_NOTES));
        entity.setTrainerId(doc.getString(Constants.FIELD_WORKOUT_TRAINER_ID));
        entity.setClientId(doc.getString(Constants.FIELD_CLIENT_ID));
        Long createdAt = doc.getLong(Constants.FIELD_CREATED_AT);
        entity.setCreatedAt(createdAt != null ? createdAt : 0L);
        return entity;
    }

    private ExerciseEntity documentToExerciseEntity(DocumentSnapshot doc, String workoutId) {
        ExerciseEntity entity = new ExerciseEntity();
        entity.setId(doc.getId());
        entity.setWorkoutId(workoutId);
        entity.setName(doc.getString(Constants.FIELD_EXERCISE_NAME));
        Long sets = doc.getLong(Constants.FIELD_SETS);
        entity.setSets(sets != null ? sets.intValue() : 0);
        Long reps = doc.getLong(Constants.FIELD_REPS);
        entity.setReps(reps != null ? reps.intValue() : 0);
        Double weight = doc.getDouble(Constants.FIELD_WEIGHT);
        entity.setWeight(weight != null ? weight : 0.0);
        Boolean completed = doc.getBoolean(Constants.FIELD_COMPLETED);
        entity.setCompleted(completed != null && completed);
        return entity;
    }
}

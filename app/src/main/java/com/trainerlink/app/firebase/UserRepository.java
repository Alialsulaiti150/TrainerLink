package com.trainerlink.app.firebase;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.lifecycle.LiveData;

import com.google.android.gms.tasks.OnCompleteListener;
import com.trainerlink.app.room.AppDatabase;
import com.trainerlink.app.room.dao.UserDao;
import com.trainerlink.app.room.entities.UserEntity;
import com.trainerlink.app.utils.Constants;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UserRepository {

    private static final String TAG = "TrainerLinkSync";

    private final UserDao userDao;
    private final FirestoreManager firestoreManager;
    private final AuthManager authManager;
    private final ExecutorService executor;
    private final Handler mainHandler;

    public UserRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        userDao = db.userDao();
        firestoreManager = FirestoreManager.getInstance();
        authManager = AuthManager.getInstance();
        executor = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());
    }

    public void syncCurrentUser() {
        syncCurrentUser(null);
    }

    public void syncCurrentUser(OnSyncCompleteListener listener) {
        String uid = authManager.getCurrentUserId();
        if (uid == null) {
            if (listener != null) {
                mainHandler.post(listener::onSyncComplete);
            }
            return;
        }
        firestoreManager.getUser(uid,
                documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        UserEntity entity = new UserEntity();
                        entity.setUid(documentSnapshot.getString(Constants.FIELD_UID));
                        entity.setEmail(documentSnapshot.getString(Constants.FIELD_EMAIL));
                        entity.setName(documentSnapshot.getString(Constants.FIELD_NAME));
                        entity.setRole(documentSnapshot.getString(Constants.FIELD_ROLE));
                        entity.setTrainerCode(documentSnapshot.getString(Constants.FIELD_TRAINER_CODE));
                        entity.setTrainerId(documentSnapshot.getString(Constants.FIELD_TRAINER_ID));
                        executor.execute(() -> {
                            try {
                                userDao.insertUser(entity);
                            } catch (Exception e) {
                                Log.e(TAG, e.getMessage(), e);
                            }
                            if (listener != null) {
                                mainHandler.post(listener::onSyncComplete);
                            }
                        });
                    } else {
                        if (listener != null) {
                            mainHandler.post(listener::onSyncComplete);
                        }
                    }
                },
                e -> {
                    Log.e(TAG, e.getMessage(), e);
                    if (listener != null) {
                        mainHandler.post(listener::onSyncComplete);
                    }
                });
    }

    public LiveData<UserEntity> getCachedUser(String uid) {
        return userDao.getUserById(uid);
    }

    public LiveData<List<UserEntity>> getCachedClientsByTrainerId(String trainerId) {
        return userDao.getClientsByTrainerId(trainerId);
    }

    public void syncClientsByTrainerId(String trainerId) {
        syncClientsByTrainerId(trainerId, null);
    }

    public void syncClientsByTrainerId(String trainerId, OnSyncCompleteListener listener) {
        firestoreManager.getClientsByTrainerId(trainerId,
                querySnapshot -> {
                    List<UserEntity> entities = new ArrayList<>();
                    for (com.google.firebase.firestore.DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        UserEntity entity = new UserEntity();
                        entity.setUid(doc.getString(Constants.FIELD_UID));
                        entity.setEmail(doc.getString(Constants.FIELD_EMAIL));
                        entity.setName(doc.getString(Constants.FIELD_NAME));
                        entity.setRole(doc.getString(Constants.FIELD_ROLE));
                        entity.setTrainerCode(doc.getString(Constants.FIELD_TRAINER_CODE));
                        entity.setTrainerId(doc.getString(Constants.FIELD_TRAINER_ID));
                        entities.add(entity);
                    }
                    executor.execute(() -> {
                        try {
                            for (UserEntity entity : entities) {
                                userDao.insertUser(entity);
                            }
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

    public void linkClientToTrainer(String clientUid, String trainerId, String trainerCode, OnCompleteListener<Void> listener) {
        firestoreManager.updateUserField(clientUid, Constants.FIELD_TRAINER_ID, trainerId, task -> {
            if (task.isSuccessful()) {
                syncCurrentUser();
                syncClientsByTrainerId(trainerId);
            }
            listener.onComplete(task);
        });
    }
}

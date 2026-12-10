package com.trainerlink.app.room.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Query;
import androidx.room.Upsert;

import com.trainerlink.app.room.entities.UserEntity;

import java.util.List;

@Dao
public interface UserDao {

    @Upsert
    void insertUser(UserEntity user);

    @Query("SELECT * FROM users")
    LiveData<List<UserEntity>> getAllUsers();

    @Query("SELECT * FROM users WHERE uid = :uid")
    LiveData<UserEntity> getUserById(String uid);

    @Query("SELECT * FROM users WHERE trainerCode = :code")
    UserEntity getTrainerByCode(String code);

    @Query("SELECT * FROM users WHERE trainerId = :trainerId")
    LiveData<List<UserEntity>> getClientsByTrainerId(String trainerId);

    @Query("DELETE FROM users")
    void deleteAllUsers();
}

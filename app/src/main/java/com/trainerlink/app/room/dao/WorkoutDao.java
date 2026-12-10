package com.trainerlink.app.room.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Query;
import androidx.room.Upsert;

import com.trainerlink.app.room.entities.WorkoutEntity;

import java.util.List;

@Dao
public interface WorkoutDao {

    @Upsert
    void insertWorkout(WorkoutEntity workout);

    @Upsert
    void insertWorkouts(List<WorkoutEntity> workouts);

    @Query("DELETE FROM workouts WHERE id = :id")
    void deleteWorkoutById(String id);

    @Query("SELECT * FROM workouts WHERE trainerId = :trainerId ORDER BY createdAt DESC")
    LiveData<List<WorkoutEntity>> getWorkoutsByTrainerId(String trainerId);

    @Query("SELECT * FROM workouts WHERE clientId = :clientId ORDER BY createdAt DESC")
    LiveData<List<WorkoutEntity>> getWorkoutsByClientId(String clientId);

    @Query("SELECT * FROM workouts WHERE id = :id")
    LiveData<WorkoutEntity> getWorkoutById(String id);

    @Query("SELECT * FROM workouts WHERE id = :id")
    WorkoutEntity getWorkoutByIdSync(String id);

    @Query("SELECT COUNT(*) FROM workouts WHERE trainerId = :trainerId")
    LiveData<Integer> getWorkoutCountByTrainerId(String trainerId);

    @Query("SELECT * FROM workouts WHERE trainerId = :trainerId AND clientId = :clientId ORDER BY createdAt DESC")
    LiveData<List<WorkoutEntity>> getWorkoutsByTrainerAndClient(String trainerId, String clientId);

    @Query("DELETE FROM workouts")
    void deleteAllWorkouts();
}

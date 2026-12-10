package com.trainerlink.app.room.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.trainerlink.app.room.entities.ExerciseEntity;

import java.util.List;

@Dao
public interface ExerciseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertExercise(ExerciseEntity exercise);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertExercises(List<ExerciseEntity> exercises);

    @Update
    void updateExercise(ExerciseEntity exercise);

    @Query("SELECT * FROM exercises WHERE workoutId = :workoutId")
    LiveData<List<ExerciseEntity>> getExercisesByWorkoutId(String workoutId);

    @Query("SELECT COUNT(*) FROM exercises WHERE completed = 1 AND workoutId IN (SELECT id FROM workouts WHERE clientId = :clientId)")
    LiveData<Integer> getCompletedExerciseCountByClientId(String clientId);

    @Query("UPDATE exercises SET completed = :completed WHERE id = :exerciseId")
    void setExerciseCompleted(String exerciseId, boolean completed);

    @Query("DELETE FROM exercises WHERE workoutId = :workoutId")
    void deleteExercisesByWorkoutId(String workoutId);

    @Query("DELETE FROM exercises")
    void deleteAllExercises();
}

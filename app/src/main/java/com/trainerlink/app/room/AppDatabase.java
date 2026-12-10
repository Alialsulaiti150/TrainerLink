package com.trainerlink.app.room;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.trainerlink.app.room.dao.ExerciseDao;
import com.trainerlink.app.room.dao.UserDao;
import com.trainerlink.app.room.dao.WorkoutDao;
import com.trainerlink.app.room.entities.ExerciseEntity;
import com.trainerlink.app.room.entities.UserEntity;
import com.trainerlink.app.room.entities.WorkoutEntity;

@Database(entities = {UserEntity.class, WorkoutEntity.class, ExerciseEntity.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase instance;

    public abstract UserDao userDao();

    public abstract WorkoutDao workoutDao();

    public abstract ExerciseDao exerciseDao();

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "trainerlink_db")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return instance;
    }
}

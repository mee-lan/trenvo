package com.example.fitness.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.fitness.data.dao.ExerciseDao
import com.example.fitness.data.dao.UserDao
import com.example.fitness.data.dao.UserDataDao
import com.example.fitness.data.dao.WorkoutDao
import com.example.fitness.data.dao.WorkoutSetDao
import com.example.fitness.data.entity.UserEntity
import com.example.fitness.data.entity.UserDataEntity
import com.example.fitness.data.entity.WorkoutEntity
import com.example.fitness.data.entity.WorkoutSetEntity
import com.example.fitness.data.entity.ExerciseEntity
import javax.inject.Inject



@Database(
    entities = [UserEntity::class, UserDataEntity::class, ExerciseEntity::class, WorkoutSetEntity::class, WorkoutEntity::class],
    version = 11,
    exportSchema = false
)

abstract class AppDatabase : RoomDatabase(){
    abstract fun userDao(): UserDao
    abstract fun userDataDao(): UserDataDao
    abstract fun exerciseDao(): ExerciseDao
    abstract fun workoutSetDao(): WorkoutSetDao
    abstract fun workoutDao(): WorkoutDao
}
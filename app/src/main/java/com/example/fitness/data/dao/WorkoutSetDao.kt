package com.example.fitness.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import com.example.fitness.data.entity.ExerciseEntity
import com.example.fitness.data.entity.WorkoutSetEntity


@Dao
interface WorkoutSetDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addExercise(workoutSet: WorkoutSetEntity)

}
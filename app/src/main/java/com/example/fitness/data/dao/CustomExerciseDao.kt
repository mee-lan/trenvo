package com.example.fitness.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.fitness.data.entity.CustomExerciseEntity
import kotlinx.coroutines.flow.Flow

    @Dao
    interface CustomExerciseDao {
        @Query("SELECT * FROM custom_exercises where ownerId = :uid")
        fun getAllCustomExercises(uid:String): Flow<List<CustomExerciseEntity>>

        @Insert(onConflict = OnConflictStrategy.REPLACE)
        suspend fun insertCustomExercise(exercise: CustomExerciseEntity)

        @Delete
        suspend fun deleteCustomExercise(exercise: CustomExerciseEntity)

        @Query("DELETE FROM custom_exercises WHERE id = :exerciseId and ownerId = :ownerId")
        suspend fun deleteCustomExerciseWithId(exerciseId: Int,ownerId: String)
    }



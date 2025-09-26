package com.example.fitness.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.fitness.data.entity.ExerciseEntity
import com.example.fitness.data.entity.WorkoutEntity
import com.example.fitness.data.entity.WorkoutSetEntity
import com.example.fitness.data.relations.WorkoutWithExercises


@Dao
interface WorkoutDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkout(workout: WorkoutEntity):Long

    @Insert
    suspend fun insertExercise(exercise: ExerciseEntity):Long

    @Insert
    suspend fun insertSet(set: WorkoutSetEntity)

    @Transaction
    suspend fun insertWorkoutWithExercisesAndSets(
        workout: WorkoutEntity,
        exercisesWithSets: List<Pair<ExerciseEntity,List<WorkoutSetEntity>>>
    )
    {
        val workoutId = insertWorkout(workout = workout)

        exercisesWithSets.forEach { (exercise,sets)->
            val exerciseId=insertExercise(exercise.copy(workoutOwnerId = workoutId))

            sets.forEach { set->
                insertSet(set.copy(exerciseOwnerId = exerciseId))
            }
        }

    }

    @Query("SELECT * FROM workouts where workoutId=:workoutId")
    suspend fun getWorkoutById(workoutId:Long): WorkoutWithExercises?


    @Query("select * from workouts order by dateTime desc LIMIT 5")
    suspend fun getRecentWorkouts():List<WorkoutWithExercises>?

    @Query("""
    SELECT * FROM workouts 
    WHERE dateTime BETWEEN :startDate AND :endDate order by dateTime desc
""")
    suspend fun getWorkoutsInRange(
        startDate: Long,
        endDate: Long
    ): List<WorkoutWithExercises>?


}
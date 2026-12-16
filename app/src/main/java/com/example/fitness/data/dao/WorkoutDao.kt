package com.example.fitness.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.fitness.data.entity.ExerciseEntity
import com.example.fitness.data.entity.WorkoutEntity
import com.example.fitness.data.entity.WorkoutSetEntity
import com.example.fitness.data.relations.WorkoutWithExercises
import com.example.fitness.model.Workout
import kotlinx.coroutines.flow.Flow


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
    ):Long
    {
        val workoutId = insertWorkout(workout = workout)

        exercisesWithSets.forEach { (exercise,sets)->
            val exerciseId=insertExercise(exercise.copy(workoutOwnerId = workoutId))

            sets.forEach { set->
                insertSet(set.copy(exerciseOwnerId = exerciseId))
            }
        }
        return workoutId

    }

    @Transaction
    @Query("SELECT * FROM workouts where userId=:userId and workoutId=:workoutId")
    suspend fun getWorkoutById(workoutId:Long,userId:String): WorkoutWithExercises?


//    @Query("select * from workouts where userId=:userId order by dateTime desc LIMIT 5")
//    suspend fun getRecentWorkouts(userId:String):List<WorkoutWithExercises>?

    // Relation reads must share one snapshot while cloud imports insert rows.
    @Transaction
    @Query("select * from workouts where userId=:userId order by dateTime desc LIMIT 5")
    fun getRecentWorkouts(userId:String): Flow<List<WorkoutWithExercises>>


    @Transaction
    @Query("""
    SELECT * FROM workouts where userId=:userId
    and dateTime BETWEEN :startDate AND :endDate order by dateTime desc
""")
    suspend fun getWorkoutsInRange(
        userId: String,
        startDate: Long,
        endDate: Long
    ): List<WorkoutWithExercises>?


    @Query("delete from workouts where userId=:userId and workoutId=:workoutId")
    suspend fun deleteWorkoutById(workoutId: Long,userId: String):Int //Int here means number of rows affected so if deleted it should be >0 if failed it is 0

    @Transaction
    @Query("select * from workouts where userId=:userId order by dateTime desc ")
    fun getAllWorkouts(userId: String):Flow<List<WorkoutWithExercises>>



}

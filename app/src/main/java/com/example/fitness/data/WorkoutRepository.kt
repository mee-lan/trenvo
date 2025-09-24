package com.example.fitness.data

import android.util.Log
import com.example.fitness.data.entity.ExerciseEntity
import com.example.fitness.data.entity.WorkoutEntity
import com.example.fitness.data.entity.WorkoutSetEntity
import com.example.fitness.model.Exercise
import com.example.fitness.model.Workout
import com.example.fitness.ui.data.exercises
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObjects
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class WorkoutRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore,
    private val roomdb: AppDatabase
) {

    suspend fun addWorkout(workout: Workout) {
        val userId = auth.currentUser?.uid

        if (userId != null) {

            try {
                db.collection("users").document(userId)
                    .collection("workouts")
                    .add(workout)
                    .await()
            } catch (e: Exception) {
                Log.e("USER", "Error adding workout", e)
            }
        }
    }

    suspend fun getWorkouts(): List<Workout> {

        val userId = auth.currentUser?.uid ?: return emptyList()

        return try {
            val snapshot = db.collection("users").document(userId)
                .collection("workouts")
                .get()
                .await()

            snapshot.toObjects<Workout>()
        } catch (e: Exception) {
            Log.e("USER", "Error getting workouts", e)
            emptyList<Workout>()
        }
    }


    suspend fun addWorkoutLocal(workout: Workout) {
        val workoutEntity = WorkoutEntity(
            name = workout.name,
            dateTime = workout.dateTime.seconds,
            hasStarted = workout.hasStarted,
        )
        val exercisesWithSets = workout.exercises.map { exercise ->
            Pair(
                first = ExerciseEntity(
                    name = exercise.name,
                    exerciseIndex = exercise.index,
                    type = exercise.type,
                    noOfSets = exercise.noOfSets,
                ), second = exercise.sets.map { set ->
                    WorkoutSetEntity(
                        setNumber = set.setNumber,
                        reps = set.reps,
                        weight = set.weight,
                        isCompleted = set.isCompleted,
                    )
                }
            )
        }

        roomdb.workoutDao().insertWorkoutWithExercisesAndSets(
            workout = workoutEntity,
            exercisesWithSets = exercisesWithSets
        )
    }

    suspend fun getWorkoutById(workoutId: Long): Workout? {
        val workoutWithExercises =
            roomdb.workoutDao().getWorkoutById(workoutId = workoutId) ?: return null
        return Workout(
            name = workoutWithExercises.workout.name,
            dateTime = workoutWithExercises.workout.dateTime.let { dateTime ->
                com.google.firebase.Timestamp(dateTime, 0)
            },
            hasStarted = workoutWithExercises.workout.hasStarted,
            exercises = workoutWithExercises.exercise.map { exerciseWithSets ->
                Exercise(
                    index = exerciseWithSets.exercise.exerciseIndex,
                    name = exerciseWithSets.exercise.name,
                    type = exerciseWithSets.exercise.type,
                    noOfSets = exerciseWithSets.exercise.noOfSets,
                    sets = exerciseWithSets.sets.map { set ->
                        com.example.fitness.model.WorkoutSet(
                            setNumber = set.setNumber,
                            reps = set.reps,
                            weight = set.weight,
                            isCompleted = set.isCompleted
                        )

                    }
                )
            }

        )
    }


}
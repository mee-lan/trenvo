package com.example.fitness.data

import android.util.Log
import androidx.room.Delete
import com.example.fitness.data.entity.ExerciseEntity
import com.example.fitness.data.entity.WorkoutEntity
import com.example.fitness.data.entity.WorkoutSetEntity
import com.example.fitness.model.Exercise
import com.example.fitness.model.StreakData
import com.example.fitness.model.Workout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObjects
import kotlinx.coroutines.tasks.await
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.temporal.TemporalAdjusters
import java.util.Calendar
import java.util.Date
import java.util.TimeZone
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.rem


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


    suspend fun addWorkoutLocal(workout: Workout):Long {
        val workoutEntity = WorkoutEntity(
            name = workout.name,
            dateTime = workout.dateTime.seconds,
            hasStarted = workout.hasStarted,
            duration = workout.duration,
            isComplete = workout.isCompleted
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

        val workoutId = roomdb.workoutDao().insertWorkoutWithExercisesAndSets(
            workout = workoutEntity,
            exercisesWithSets = exercisesWithSets
        )
        return workoutId
    }

    suspend fun getWorkoutById(workoutId: Long): Workout? {
        val workoutWithExercises =
            roomdb.workoutDao().getWorkoutById(workoutId = workoutId) ?: return null

        return convertSingleWorkoutEntityToWorkoutModel(workoutWithExercises)
    }

    suspend fun getRecentWorkouts(): List<Workout>? {
        val workoutWithExercisesList =
            roomdb.workoutDao().getRecentWorkouts() ?: emptyList()

        return convertWorkoutEntityToWorkoutModel(workoutWithExercisesList)

    }

    suspend fun getAllWorkouts(): List<Workout>? {
        val workoutWithExercisesList =
            roomdb.workoutDao().getAllWorkouts() ?: emptyList()

        return convertWorkoutEntityToWorkoutModel(workoutWithExercisesList)

    }


    suspend fun getLastThirtyFiveDaysWorkout(): List<Workout> {
        val startAndEndDatePair = getFiveWeeksStartAndEndDate()
        val startDate = startAndEndDatePair.first
        val endDate = startAndEndDatePair.second

        val zone = ZoneId.systemDefault()


        // Convert LocalDate to seconds since epoch (start of day UTC)
        val startSeconds = startDate.atStartOfDay(zone).toEpochSecond()
        val endSeconds = endDate.plusDays(1).atStartOfDay(zone).toEpochSecond() - 1

        val workoutWithExercisesList =
            roomdb.workoutDao().getWorkoutsInRange(startDate = startSeconds, endDate = endSeconds)
                ?: emptyList()

//        Log.d("STREAK_DEBUG", "Raw Room data: $workoutWithExercisesList")

        val workouts = convertWorkoutEntityToWorkoutModel(workoutWithExercisesList)

//        Log.d("STREAK_DEBUG", "Converted workouts: $workouts")
//        Log.d("35Days workout", "Fetched ${workouts.size} workouts from last 35 days")

        return workouts

    }

//    fun convertToStreak

    fun generateStreakData(workouts: List<Workout>): List<StreakData> {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val endDate = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SATURDAY))

        val startDate = endDate.minusDays(34)

        // Defensive: filter out invalid timestamps (e.g., 0 or negative)
        val workoutDates = workouts.mapNotNull { workout ->
            try {
                if (workout.dateTime.seconds > 0) {
                    Instant.ofEpochSecond(workout.dateTime.seconds)
                        .atZone(zone)
                        .toLocalDate()
                } else null
            } catch (e: Exception) {
                null
            }
        }
        Log.d("Workout Dates", "workout dates: $workoutDates ")

//        Log.d("STREAK_DEBUG", "Workout dates: $workoutDates")
//        Log.d("STREAK_DEBUG", "Streak range: $startDate to $endDate")

        val streakDays = mutableListOf<StreakData>()
        var cursor = startDate

        while (!cursor.isAfter(endDate)) {
            val dayMillis = cursor.atStartOfDay(zone).toInstant().toEpochMilli()


            val count = workoutDates.count { it.isEqual(cursor) }

            val isActive = count > 0
            // Map day: Sunday=1, Monday=2, ..., Saturday=7
            val dayOfWeek = when (cursor.dayOfWeek) {
                DayOfWeek.SUNDAY -> 1
                DayOfWeek.MONDAY -> 2
                DayOfWeek.TUESDAY -> 3
                DayOfWeek.WEDNESDAY -> 4
                DayOfWeek.THURSDAY -> 5
                DayOfWeek.FRIDAY -> 6
                DayOfWeek.SATURDAY -> 7
            }
            streakDays.add(
                StreakData(
                    dateInMilis = dayMillis,
                    day = dayOfWeek,
                    isActive = isActive,
                    count =count
                )
            )
            Log.d("STREAK_DEBUG", "Streak day: $cursor, millis: $dayMillis, isActive: $isActive, dayOfWeek: $dayOfWeek")
            cursor = cursor.plusDays(1)
        }

        return streakDays
    }

    suspend fun deleteWorkoutById(workoutId: Long): Boolean{
        val res= roomdb.workoutDao().deleteWorkoutById(workoutId)

        Log.d("DELETE", "deleteWorkoutById: $res workoutID: $workoutId")
        return if (res>0) true else false
    }

    /**
     * Gets the start and end dates for the 5-week streak calendar.
     * @return Pair of (startDate, endDate) as LocalDate objects
     */
    private fun getFiveWeeksStartAndEndDate(): Pair<LocalDate, LocalDate> {
        val today = LocalDate.now(ZoneId.systemDefault())
        val endDate = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SATURDAY))
        val startDate = endDate.minusDays(34) // 5 weeks = 35 days, so start is 34 days before

        return Pair(startDate, endDate)
    }
}


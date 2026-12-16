package com.example.fitness.data

import android.util.Log
import androidx.room.Delete
import com.example.fitness.data.entity.CustomExerciseEntity
import com.example.fitness.data.entity.ExerciseEntity
import com.example.fitness.data.entity.WorkoutEntity
import com.example.fitness.data.entity.WorkoutSetEntity
import com.example.fitness.model.Exercise
import com.example.fitness.model.StreakData
import com.example.fitness.model.Workout
import com.example.fitness.ui.model.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.toObjects
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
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
    private val roomdb: AppDatabase,
    private val userRepository: UserRepository,
) {

    val currentUserId: Flow<String?> = userRepository.getUser()
        .map { authResult ->
            (authResult as? AuthResult.Success)?.user?.userId
        }
        .distinctUntilChanged()


    suspend fun addWorkoutRemote(workout: Workout?) {
        val userId = auth.currentUser?.uid

        if (userId != null && workout != null) {

            try {
                val reference = db.collection("users").document(userId)
                    .collection("workouts")
                    .document()
                reference.set(workout).addOnFailureListener { error ->
                    Log.e("USER", "Error syncing workout", error)
                }
                // Wait for the durable local cache, not the server acknowledgement.
                // Firestore's persistent write queue uploads this when connectivity returns.
                reference.get(Source.CACHE).await()
            } catch (e: Exception) {
                Log.e("USER", "Error adding workout", e)
            }
        }
    }

    suspend fun getWorkoutsRemote(): List<Workout> {

        val userId = auth.currentUser?.uid ?: return emptyList()

        Log.d("WORKOUTS_REMOTE", "userid: $userId ")

        return try {
            val snapshot = db.collection("users").document(userId)
                .collection("workouts")
                .get()
                .await()

            snapshot.documents.forEach { doc ->
                Log.d("WORKOUTS_REMOTE", "doc.id=${doc.id} data=${doc.data}")
            }

            snapshot.toObjects<Workout>()
        } catch (e: Exception) {
            Log.e("USER", "Error getting workouts", e)
            emptyList<Workout>()
        }
    }

    suspend fun addWorkoutsFromRemoteToLocal() {

        val userId = currentUserId.first() ?: return

        val remoteWorkouts = getWorkoutsRemote()

        Log.d("SYNC", "REMOTE: $remoteWorkouts: ")

        remoteWorkouts.forEach { workout ->
            val existingWorkout =
                roomdb.workoutDao().getWorkoutById(workoutId = workout.id, userId = userId)
            if (existingWorkout == null) {
                addWorkoutLocal(workout = workout, userId = userId)
                Log.d("SYNC", "Synced workout from remote to local: $workout ")
            } else {
                Log.d("SYNC", "Workout already exists locally, skipping: $workout ")
            }
        }

    }


    suspend fun addWorkoutLocal(workout: Workout, userId: String): Long {
        val workoutEntity = WorkoutEntity(
            workoutId = workout.id,
            name = workout.name,
            dateTime = workout.dateTime.seconds,
            hasStarted = workout.hasStarted,
            duration = workout.duration,
            isComplete = workout.isCompleted,
            userId = userId
        )
        val exercisesWithSets = workout.exercises.map { exercise ->
            Pair(
                first = ExerciseEntity(
                    name = exercise.name,
                    exerciseIndex = exercise.index,
                    type = exercise.type,
                    noOfSets = exercise.noOfSets,
                    note = exercise.note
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

    suspend fun deleteWorkoutRemote(workoutId: Long) {
        val uid = currentUserId.first()  // suspend until currentUserId emits
        if (uid.isNullOrEmpty()) return
        try {
            val querySnapshot = db.collection("users").document(uid)
                .collection("workouts")
                .whereEqualTo("id", workoutId)
                .get()
                .await()

            for (document in querySnapshot.documents) {
                document.reference.delete().await()
                Log.d("DELETE_REMOTE", "Deleted workout with id $workoutId from remote")
            }
        } catch (e: Exception) {
            Log.e("DELETE_REMOTE", "Error deleting workout with id $workoutId", e)
        }

    }

    suspend fun getWorkoutById(workoutId: Long): Workout? {
        val uid = currentUserId.first() ?: return null

        val workoutWithExercises =
            roomdb.workoutDao().getWorkoutById(workoutId = workoutId, userId = uid)
                ?: return null

        return convertSingleWorkoutEntityToWorkoutModel(workoutWithExercises)

    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun getRecentWorkouts(): Flow<List<Workout>> =
        currentUserId.flatMapLatest { uid ->
            if (uid.isNullOrEmpty()) {
                flowOf(emptyList())
            } else {
                roomdb.workoutDao()
                    .getRecentWorkouts(uid) // returns Flow<List<WorkoutEntity>>
                    .map { entities -> convertWorkoutEntityToWorkoutModel(entities) }
                    .distinctUntilChanged()
            }
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun getCustomWorkouts(): Flow<List<Exercise>> = currentUserId.flatMapLatest { uid ->
        if (uid.isNullOrEmpty()) flowOf(emptyList())
        else roomdb.customExerciseDao()
                .getAllCustomExercises(uid)
                .map { convertCustomExerciseEntityToExerciseModel(it) }
                .distinctUntilChanged()
                .onStart { emit(emptyList()) }
    }


    suspend fun createCustomExercise(
        exercise: Exercise
    ) {
        val uid = currentUserId.first() ?: return

        val id = roomdb.customExerciseDao().insertCustomExercise(
            CustomExerciseEntity(
                name = exercise.name,
                type = exercise.type,
                ownerId = uid
            )
        )
        Log.d("CUSTOM_EXERCISE", "customExerciseid:$id ")
    }

    suspend fun deleteCustomExerciseWithId(
        exerciseId: Int
    ) {
        val uid = currentUserId.first() ?: return

        roomdb.customExerciseDao().deleteCustomExerciseWithId(exerciseId=exerciseId, ownerId=uid)
        Log.d("CUSTOM_EXERCISE", "Deleted custom exercise: with id $exerciseId ")
    }



    @OptIn(ExperimentalCoroutinesApi::class)
    fun getAllWorkouts(): Flow<List<Workout>> =

        currentUserId.flatMapLatest { uid ->
            if (uid.isNullOrEmpty()) flowOf(emptyList())
            else
                roomdb.workoutDao()
                    .getAllWorkouts(uid)
                    .map { convertWorkoutEntityToWorkoutModel(it) }
                    .distinctUntilChanged()

        }



    suspend fun getLastThirtyFiveDaysWorkout(): List<Workout>? {

        val uid = currentUserId.first() ?: return null


        val startAndEndDatePair = getFiveWeeksStartAndEndDate()
        val startDate = startAndEndDatePair.first
        val endDate = startAndEndDatePair.second

        val zone = ZoneId.systemDefault()


        // Convert LocalDate to seconds since epoch (start of day UTC)
        val startSeconds = startDate.atStartOfDay(zone).toEpochSecond()
        val endSeconds = endDate.plusDays(1).atStartOfDay(zone).toEpochSecond() - 1

        val workoutWithExercisesList =
            roomdb.workoutDao().getWorkoutsInRange(startDate = startSeconds, endDate = endSeconds,userId = uid)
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

        // Pair each workout with its LocalDate
        val workoutsWithDate = workouts.mapNotNull { workout ->
            try {
                if (workout.dateTime.seconds > 0) {
                    val date = Instant.ofEpochSecond(workout.dateTime.seconds)
                        .atZone(zone)
                        .toLocalDate()
                    date to workout
                } else null
            } catch (e: Exception) {
                null
            }
        }

        val streakDays = mutableListOf<StreakData>()
        var cursor = startDate

        while (!cursor.isAfter(endDate)) {
            val dayMillis = cursor.atStartOfDay(zone).toInstant().toEpochMilli()

            val workoutsOnDay = workoutsWithDate.filter { it.first.isEqual(cursor) }.map { it.second }

            val workoutCount = workoutsOnDay.size
            val exerciseCount = workoutsOnDay.sumOf { it.exercises.size }
            val setsCount = workoutsOnDay.sumOf { workout -> workout.exercises.sumOf { workout-> workout.sets.sumOf { if (it.isCompleted) 1 else 0 }} }

            Log.d("STREAK_DATA", "$workoutCount $exerciseCount: ")

            val isActive = workoutCount > 0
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
                    workoutCount = workoutCount,
                    exerciseCount = exerciseCount,
                    setsCount = setsCount
                )
            )

            cursor = cursor.plusDays(1)
        }

        return streakDays
    }


    suspend fun deleteWorkoutById(workoutId: Long): Boolean?{
        val uid = currentUserId.first() ?: return null

        val res= roomdb.workoutDao().deleteWorkoutById(workoutId=workoutId,userId = uid)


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

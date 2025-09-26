package com.example.fitness.ui

import android.util.Log
import androidx.compose.runtime.remember
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitness.data.UserRepository
import com.example.fitness.data.WorkoutRepository
import com.example.fitness.model.Exercise
import com.example.fitness.model.StreakData
import com.example.fitness.model.User
import com.example.fitness.model.Workout
import com.example.fitness.model.WorkoutSet
import com.example.fitness.ui.data.exercises
import com.google.type.DateTime
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Date
import javax.inject.Inject

//private val HomeScreenViewModel.repository: Any

@HiltViewModel
open class HomeScreenViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val workoutRepository: WorkoutRepository
) : ViewModel() {


    // ViewModel implementation
    private val _user = MutableStateFlow<User?>(null)
    val user = _user.asStateFlow()

    private val _currentWorkout = MutableStateFlow<Workout?>(null)
    val currentWorkout = _currentWorkout.asStateFlow()

    private val _filteredExercise = MutableStateFlow<List<Exercise>>(exercises)
    val filteredExercise = _filteredExercise.asStateFlow()


    private val _recentWorkouts = MutableStateFlow<List<Workout>?>(emptyList())
    val recentWorkouts = _recentWorkouts.asStateFlow()

    private val _streakData = MutableStateFlow<List<StreakData>?>(emptyList())
    val streakData = _streakData.asStateFlow()


    init {
        viewModelScope.launch {
            fetchStreakData()
            fetchRecentWorkouts()
        }
    }


    suspend fun fetchRecentWorkouts() {
            val workouts = workoutRepository.getRecentWorkouts()
            _recentWorkouts.value = workouts
            Log.d("RECENT_WORKOUTS", "fetchRecentWorkouts: ${recentWorkouts.value.toString()}")
    }

    suspend fun fetchStreakData(){
            val workouts = workoutRepository.getLastThirtyFiveDaysWorkout()
            val streakData = workoutRepository.generateStreakData(workouts)
            _streakData.value = streakData
            Log.d("STREAK_DATA", "fetchStreakData: ${streakData.toString()}")
    }

    fun loadUser(userId: String) {
        viewModelScope.launch {
            val fetchedUser = userRepository.getUser()
            _user.value = fetchedUser
        }
        Log.d("REPO", "getUser: ${user.value?.email}")

    }

    suspend fun createWorkout(name: String = "") {
        _currentWorkout.value = Workout(
            name = name,
            exercises = emptyList(),
        )
    }

    suspend fun updateWorkoutName(
        workoutName: String
    ) {
        if (_currentWorkout.value == null) {
            createWorkout(name = workoutName)
        } else {
            _currentWorkout.update { workout ->
                workout?.copy(name = workoutName)
            }
            Log.d("WORKOUT_NAME", "updateWorkoutName: ${currentWorkout.value?.name} ")
        }
    }

    fun updateSearchField(
        searchText: String
    ) {
//        val filteredExercises = remember(query, exercises) {
        _filteredExercise.value =
            if (searchText.isBlank()) {
                exercises
            } else {
                exercises.filter { it.name.contains(searchText, ignoreCase = true) }
            }
    }

    fun addExercise(
        exerciseId: Int
    ) {
        val exercise = exercises[exerciseId]


        if (currentWorkout.value != null) {
            for (index in 1..(currentWorkout.value?.exercises?.size ?: 1)) {
                if (exercises[exerciseId].name == currentWorkout.value?.exercises[index - 1]?.name) {
                    return
                }
            }
        }
        _currentWorkout.update { workout ->
            workout?.copy(exercises = workout.exercises.plus(exercise))
        }
    }


    fun addSet(
        exerciseIndex: Int
    ) {
//        val noOfSets = _currentWorkout.value?.exercises[exerciseIndex]?.noOfSets?:3
        _currentWorkout.update { workout ->
            workout?.copy(exercises = workout.exercises.mapIndexed { index, exercise ->
                if (index == exerciseIndex) {
                    exercise.copy(
                        noOfSets = exercise.noOfSets + 1,
                        sets = exercise.sets.plus(
                            WorkoutSet(setNumber = exercise.noOfSets + 1)
                        )
                    )

                } else {
                    exercise
                }
            })
        }
    }

    fun removeSet(
        exerciseIndex: Int,
    ) {
        _currentWorkout.update { workout ->
            workout?.copy(exercises = workout.exercises.mapIndexed { index, exercise ->
                if (index == exerciseIndex) {
                    exercise.copy(
                        noOfSets = exercise.noOfSets - 1,
                        sets = exercise.sets.filterIndexed { index, set ->
                            index != exercise.sets.size - 1
                        }
                    )
                } else {
                    exercise
                }
            })
        }
    }

    fun removeSelectedExercise(
        exerciseIndex: Int
    ) {
        if (_currentWorkout.value == null) {
            return
        }
        _currentWorkout.update { workout ->
            workout?.copy(exercises = workout.exercises.filterIndexed { index, exercise ->
                index != exerciseIndex
            })
        }

    }



    fun updateReps(
        reps: Int?,
        exerciseIndex: Int,
        setIndex: Int
    ) {
        _currentWorkout.update { workout ->
            workout?.copy(
                exercises = workout.exercises.map { exercise ->
                    if (exercise.name == exercises[exerciseIndex].name) {
                        exercise.copy(
                            sets = exercise.sets.mapIndexed { idx, set ->
                                if (idx == setIndex) {
                                    set.copy(reps = reps ?: 0)
                                } else set
                            }
                        )
                    } else exercise
                }
            )
        }
    }

    fun updateWeight(
        weight: Float?,
        exerciseIndex: Int,
        setIndex: Int
    ) {
        _currentWorkout.update { workout ->
            workout?.copy(
                exercises = workout.exercises.map { exercise ->
                    if (exercise.name == exercises[exerciseIndex].name) {
                        exercise.copy(
                            sets = exercise.sets.mapIndexed { idx, set ->
                                if (idx == setIndex) {
                                    set.copy(weight = weight ?: 0.0f)
                                } else set
                            }
                        )
                    } else exercise
                }
            )
        }
    }

    fun completeSet(
        setIndex: Int,        // 1-based
        exerciseIndex: Int    // 0-based
    ) {
        _currentWorkout.update { workout ->
            workout?.copy(
                exercises = workout.exercises.mapIndexed { idx, exercise ->
                    if (idx == exerciseIndex) {
                        exercise.copy(
                            sets = exercise.sets.mapIndexed { sIdx, set ->
                                if (sIdx == setIndex) set.copy(isCompleted = !set.isCompleted)
                                else set
                            }
                        )
                    } else exercise
                }
            )
        }
    }

    fun startWorkout() {
        //update dateTime to current time
        _currentWorkout.update { workout ->
            workout?.copy(hasStarted = true)
        }
        _currentWorkout.update { workout ->
            workout?.copy(dateTime = com.google.firebase.Timestamp.now())
        }
    }



    suspend fun onWorkoutComplete(
        duration:String
    ){
//        userRepository.
        val snapshot = _currentWorkout.value?.copy(duration = duration)
        if (snapshot!=null) {
            workoutRepository.addWorkoutLocal(
                snapshot
            )
        }
        Log.d("WORKOUT_COMPLETE", "onWorkoutComplete: ${snapshot.toString()}")

        clearActiveWorkout()

    }





    fun clearActiveWorkout() {
        _currentWorkout.value = null
    }

}
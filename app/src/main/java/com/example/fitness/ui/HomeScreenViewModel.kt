package com.example.fitness.ui

import android.util.Log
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
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.ZoneId
import java.time.format.DateTimeFormatter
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

    private val _workoutDetail = MutableStateFlow<Workout?>(null)
    val workoutDetail = _workoutDetail.asStateFlow()

    private  val _allWorkouts = MutableStateFlow<List<Workout>?>(null)
    val allWorkouts = _allWorkouts.asStateFlow()

    private val _filteredExercise = MutableStateFlow<List<Exercise>>(exercises)
    val filteredExercise = _filteredExercise.asStateFlow()


    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    val filteredWorkouts = combine(_allWorkouts, _searchQuery) { workouts, query ->
        if (query.isBlank()) workouts
        else workouts?.filter {
                it.name.contains(query, ignoreCase = true) ||
                it.exercises.any { exercise -> exercise.name.contains(query, ignoreCase = true) } ||
                DateTimeFormatter.ofPattern("EEE MMM dd, HH:mm a").format(it.dateTime.toDate().toInstant()
                    .atZone(ZoneId.systemDefault()).toLocalDateTime())
                    .contains(query, ignoreCase = true)
            }

    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )


    private val _recentWorkouts = MutableStateFlow<List<Workout>?>(emptyList())
    val recentWorkouts = _recentWorkouts.asStateFlow()

    private val _streakData = MutableStateFlow<List<StreakData>?>(emptyList())
    val streakData = _streakData.asStateFlow()


    init {
        viewModelScope.launch {
            fetchStreakData()
            fetchRecentWorkouts()
            fetchAllWorkouts()

        }
    }


    suspend fun fetchAllWorkouts(){
            val workouts = workoutRepository.getAllWorkouts()
            _allWorkouts.value = workouts
//            Log.d("ALL_WORKOUTS", "fetchAllWorkouts: ${allWorkouts.value.toString()}"

    }
    suspend fun fetchRecentWorkouts() {
        val workouts = workoutRepository.getRecentWorkouts()
        _recentWorkouts.value = workouts
//            Log.d("RECENT_WORKOUTS", "fetchRecentWorkouts: ${recentWorkouts.value.toString()}"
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

    fun populateWorkoutDetailWithIndex(workoutId:Int){
        val workout = recentWorkouts.value?.get(workoutId)
        _workoutDetail.value=workout
        Log.d("WORKOUT", "populateWorkoutDetailWithIndex: ${workout.toString()}")
        Log.d("WORKOUT_DETAIL", "populateWorkoutDetailWithIndex: ${_workoutDetail.value} ")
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

    fun updateExerciseSearchField(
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

    fun updateWorkoutSearchField(
        searchText: String
    ) {
        _searchQuery.value = searchText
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
        _filteredExercise.update { exercise ->
            exercise.filter {
                it.name != exercises[exerciseId].name

            }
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

        val current = _currentWorkout.value ?: return

        // grab the exercise first (before removing it)
        val removedExercise = current.exercises.getOrNull(exerciseIndex) ?: return

        // update workout with exercise removed
        _currentWorkout.update { workout ->
            workout?.copy(
                exercises = workout.exercises.filterIndexed { index, _ ->
                    index != exerciseIndex
                }
            )
        }

        // push removed exercise into filtered list
        _filteredExercise.update { filtered ->
            listOf(removedExercise) + filtered
        }

    }



    fun updateReps(
        reps: Int?,
        setIndex: Int,
        exerciseIndex: Int,
    ) {

        Log.d("REPS", "GOT reps $reps, setindex $setIndex, exerciseindex $exerciseIndex: ")
        _currentWorkout.update { workout ->
            workout?.copy(
                exercises = workout.exercises.mapIndexed { index, exercise ->
                    if (exerciseIndex == index) {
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
                exercises = workout.exercises.mapIndexed { index, exercise ->
                    if (exerciseIndex == index) {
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
        duration:String,
        isCompleted: Boolean
    ){
//        userRepository.
        val snapshot = _currentWorkout.value?.copy(duration = duration, isCompleted = isCompleted)
        if (snapshot!=null) {
            val workoutId = workoutRepository.addWorkoutLocal(
                snapshot
            )
            _currentWorkout.update {
                workout -> workout?.copy(id = workoutId)
            }
        }
        Log.d("WORKOUT_COMPLETE", "onWorkoutComplete: ${snapshot.toString()}")

        clearActiveWorkout()

    }

    suspend fun deleteWorkout(workoutId: Long?): Boolean{
        if (workoutId!=null) {
            val res= workoutRepository.deleteWorkoutById(workoutId)
            return res
        }
        else return false
    }



    fun clearActiveWorkout() {
        _currentWorkout.value = null
        _filteredExercise.value= exercises
    }

}
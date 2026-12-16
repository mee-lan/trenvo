package com.example.fitness.ui

import android.app.Activity
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitness.data.Auth
import com.example.fitness.data.UserRepository
import com.example.fitness.data.WorkoutRepository
import com.example.fitness.model.Exercise
import com.example.fitness.model.StreakData
import com.example.fitness.model.Workout
import com.example.fitness.model.WorkoutSet
import com.example.fitness.ui.data.exercises
import com.example.fitness.ui.model.AuthResult
import com.example.fitness.ui.model.AuthState
import com.example.fitness.ui.model.ScreenState
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Dispatcher
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject

//private val HomeScreenViewModel.repository: Any

@HiltViewModel
open class MainViewModel @Inject constructor(
    private val googleAuth: Auth,
    private val userRepository: UserRepository,
    private val workoutRepository: WorkoutRepository
) : ViewModel() {


    // ViewModel implementation

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState = _authState.asStateFlow()


    private val _screenState = MutableStateFlow<ScreenState>(ScreenState.Idle)
    val screenState = _screenState.asStateFlow()

    val user = userRepository.getUser()
        .map { result ->
            if (result is AuthResult.Success) result.user else null
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5000),
            initialValue = null
        )

    private val _currentWorkout = MutableStateFlow<Workout?>(null)
    val currentWorkout = _currentWorkout.asStateFlow()

    val customExercises: StateFlow<List<Exercise>> = workoutRepository.getCustomWorkouts()
        .onEach { Log.d("CUSTOM_EXERCISES", "allExercises: ${it.size} ") }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5000),
            initialValue = emptyList<Exercise>()
        )

    private val _workoutDetail = MutableStateFlow<Workout?>(null)
    val workoutDetail = _workoutDetail.asStateFlow()

    val allWorkouts: StateFlow<List<Workout>> = workoutRepository.getAllWorkouts()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _searchText = MutableStateFlow("")
    val searchText: StateFlow<String> = _searchText


    val allExercises: StateFlow<List<Exercise>> = customExercises.map { customExercises -> exercises + customExercises }
        .onEach {
            Log.d("ALL_EXERCISES", "allExercises: ${it.size} ")
            Log.d("ALL_EXERCISES", "customExercises: ${customExercises.value.size} ")
        }
        .flowOn(Dispatchers.Default)
        .stateIn(
        viewModelScope,
            started = SharingStarted.Eagerly,
        exercises // initial value
    )

    val filteredExercises: StateFlow<List<Exercise>> =
        combine(
            customExercises, // Flow<List<Exercise>>
            _searchText       // Flow<String>
        ) { custom, query ->
            val allExercises = custom + exercises
            if (query.isBlank()) allExercises
            else allExercises.filter { it.name.contains(query, ignoreCase = true) }
        }
            .flowOn(Dispatchers.Default)
            .stateIn(
            viewModelScope,
            SharingStarted.Lazily,
            exercises // initial value
        )


    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    val filteredWorkouts = combine(allWorkouts, _searchQuery) { workouts, query ->
            delay(100) // debounce for 100ms
            if (query.isBlank()) workouts
            else workouts.filter {
                it.name.contains(query, ignoreCase = true) ||
                        it.exercises.any { exercise ->
                            exercise.name.contains(
                                query,
                                ignoreCase = true
                            )
                        } ||
                        DateTimeFormatter.ofPattern("EEE MMM dd, HH:mm a").format(
                            it.dateTime.toDate().toInstant()
                                .atZone(ZoneId.systemDefault()).toLocalDateTime()
                        )
                            .contains(query, ignoreCase = true)
            }

    }
        .flowOn(Dispatchers.Default)
        .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )


    val recentWorkouts: StateFlow<List<Workout>> = workoutRepository.getRecentWorkouts()
        .stateIn( // convert flow to StateFlow
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5000),
            initialValue = emptyList()
        )


    private val _streakData = MutableStateFlow<List<StreakData>?>(emptyList())
    val streakData = _streakData.asStateFlow()


    init {
        viewModelScope.launch {
//            loadUser()
            fetchStreakData()
        }

    }


    fun signUpWithGoogle(
        activity: Activity,
        launcher: ActivityResultLauncher<IntentSenderRequest>
    ) {

        _authState.value = AuthState.Loading

        googleAuth.startGoogleSignIn(
            activity = activity,
            launcher = launcher,
            onFailure = { exception ->
                _authState.value =
                    AuthState.Error(exception.localizedMessage ?: "Google Sign-In failed")
                Log.e("GOOGLE_SIGN_IN", "Google Sign-In failed", exception)
            }
        )
    }

    fun signUpWithGoogleCancel() {
        _authState.value = AuthState.Error("Sign in cancelled by user")
    }

    fun signUpWithGoogleSuccess() {
        _authState.value = AuthState.Idle
    }


    suspend fun fetchStreakData() {
        val workouts = workoutRepository.getLastThirtyFiveDaysWorkout()
        val streakData: List<StreakData> =
            workoutRepository.generateStreakData(workouts ?: emptyList())
        _streakData.value = streakData
        Log.d("STREAK_DATA", "fetchStreakData: ${streakData.toString()}")
    }


    fun signUpUser(name: String, email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading

            when (val result =
                userRepository.signUpUser(name = name, email = email, password = password)) {
                is AuthResult.Loading -> _authState.value = AuthState.Loading
                is AuthResult.Success -> _authState.value =
                    AuthState.SignUpSuccess(result.user.userId)

                is AuthResult.Error -> _authState.value = AuthState.Error(result.message)
                is AuthResult.LoggedOut -> _authState.value = AuthState.Idle
            }
        }
    }

    suspend fun loginUser(email: String, password: String) {
        _authState.value = AuthState.Loading

        when (val result = userRepository.loginUser(email = email, password = password)) {
            is AuthResult.Loading -> _authState.value = AuthState.Loading
            is AuthResult.Success -> {
                _authState.value = AuthState.LoginSuccess(result.user.userId)
            }

            is AuthResult.Error -> _authState.value = AuthState.Error(result.message)
            is AuthResult.LoggedOut -> _authState.value = AuthState.Idle

        }
    }


    fun loadUser() {
        _authState.value = AuthState.Loading

        viewModelScope.launch {
            val fetchedUser = userRepository.getUser()
//            _user.value = fetchedUser
        }

        Log.d("REPO", "getUser: ${user.value?.email}")
//        resetAuthState()
    }

    fun createCustomExercise(
        exerciseName: String,
        exerciseType: String,
    ) {
        if (exerciseName.isNotBlank() && exerciseType.isNotBlank()) {
            viewModelScope.launch {
                workoutRepository.createCustomExercise(
                    Exercise(name = exerciseName, type = exerciseType)
                )
            }

        }

    }
    fun deleteCustomExercise(exerciseId: Int) {
        viewModelScope.launch {
            workoutRepository.deleteCustomExerciseWithId(exerciseId)
        }
    }


    suspend fun createWorkout(name: String = "") {
        _currentWorkout.value = Workout(
            name = name,
            exercises = emptyList(),
        )
    }

    fun populateWorkoutDetailWithIndex(workoutId: Int) {
        _screenState.value= ScreenState.Loading
        val workout = recentWorkouts.value[workoutId]
        _workoutDetail.value = workout
        Log.d("WORKOUT", "populateWorkoutDetailWithIndex: ${workout.toString()}")
        Log.d("WORKOUT_DETAIL", "populateWorkoutDetailWithIndex: ${_workoutDetail.value} ")
        _screenState.value= ScreenState.Idle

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
        _searchText.value = searchText
    }

    fun updateExerciseNote(
        note: String,
        exerciseIndex: Int
    ) {
        _currentWorkout.update { workout ->
            workout?.copy(exercises = workout.exercises.mapIndexed { index, exercise ->
                if (index == exerciseIndex) {
                    exercise.copy(
                        note = note
                    )

                } else {
                    exercise
                }
            })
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

        val newExercise = allExercises.value.find { it -> it.index == exerciseId }
        Log.d("ADD_EXERCISE", "allExercise: ${allExercises.value.size} ")
        Log.d("ADD_EXERCISE", "new exercise $newExercise: exerciseId: $exerciseId ")
        Log.d("ADD_EXERCISE", "custom exercise ${customExercises.value}: ")
        if (newExercise != null) {
            Log.d("ADD_EXERCISE", "inside the loop $exerciseId ")

//            currentWorkout.value?.exercises?.forEach { exercise ->
//                if (exercise.index == exerciseId) {
//                    Log.d("ADD_EXERCISE", "already found exercise with index $exerciseId ")
//                    return
//                }
//            }
            _currentWorkout.update { workout ->
                workout?.copy(exercises = workout.exercises.plus(newExercise))

            }
            Log.d("ADD_EXERCISE", "selected = ${currentWorkout.value?.exercises}: ")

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
        duration: String,
        isCompleted: Boolean
    ) {
        if (_screenState.value == ScreenState.Loading) return
        val user = user.value ?: return
        val workout = _currentWorkout.value ?: return
        _screenState.value = ScreenState.Loading

        try {
            val snapshot = workout.copy(
                duration = duration,
                isCompleted = isCompleted,
                hasStarted = false
            )
            val workoutId = workoutRepository.addWorkoutLocal(
                workout = snapshot, userId = user.userId
            )
            workoutRepository.addWorkoutRemote(
                workout = snapshot.copy(id = workoutId)
            )
            _currentWorkout.value = null
        } finally {
            _screenState.value = ScreenState.Idle
        }
    }

    suspend fun deleteWorkout(workoutId: Long?) {

        _screenState.value= ScreenState.Loading

        if (workoutId != null) {
            withContext(Dispatchers.IO) {
                workoutRepository.deleteWorkoutById(workoutId)
                workoutRepository.deleteWorkoutRemote(workoutId)
            }

        }

        _screenState.value= ScreenState.Idle

    }


    fun resetAuthState() {
        _authState.value = AuthState.Idle
    }

    fun clearActiveWorkout() {
        _currentWorkout.value = null
    }

    fun clearData() {
        _currentWorkout.value = null
        _streakData.value = null
        _workoutDetail.value = null
    }

    suspend fun signOut() {
        _screenState.value= ScreenState.Loading
        clearData()
        _searchText.value = ""
        _searchQuery.value = ""
        resetAuthState()
        Firebase.auth.signOut()
        _screenState.value= ScreenState.Idle

    }

}


package com.example.fitness

import android.app.Activity
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.fitness.data.Auth
import com.example.fitness.data.UserRepository
import com.example.fitness.data.WorkoutRepository
import com.example.fitness.model.Exercise
import com.example.fitness.model.User
import com.example.fitness.model.Workout
import com.example.fitness.model.WorkoutSet
import com.example.fitness.ui.HomeScreenViewModel
import com.example.fitness.ui.screens.ActiveWorkoutScreen
import com.example.fitness.ui.screens.HomeScreen
import com.example.fitness.ui.screens.LoginScreen
import com.example.fitness.ui.screens.WorkoutSelectScreen
import com.example.fitness.ui.theme.FitnessTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import javax.inject.Inject


@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private lateinit var auth: Auth
    private lateinit var googleSignInLauncher: ActivityResultLauncher<IntentSenderRequest>

    @Inject
    lateinit var userRepo: UserRepository

    @Inject
    lateinit var workoutRepo: WorkoutRepository

    val viewmodel: HomeScreenViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        lifecycleScope.launch {
//

            workoutRepo.addWorkoutLocal(
                workout = Workout(
                    name = "Leg Day",
                    exercises = listOf(
                        Exercise(
                            index = 0,
                            name = "Squats",
                            type = "Legs",
                            sets = listOf(
                                WorkoutSet(
                                    setNumber = 1, reps = 10, weight = 20.0f
                                ),
                                WorkoutSet(
                                    setNumber = 2, reps = 10, weight = 30.0f
                                )
                            ),
                        ),
                        Exercise(
                            index=1,
                            name = "Lunges",
                            type = "Legs",
                            sets = listOf(
                                WorkoutSet(
                                    setNumber = 1, reps = 10, weight = 20.0f
                                ),
                                WorkoutSet(
                                    setNumber = 2, reps = 10, weight = 30.0f
                                )
                            ),
                        )
                    )
                )
            )


            Log.d("GET WORKOUT", "workout: ${workoutRepo.getWorkoutById(1).toString()} ")
        }

        Log.d("SAVED USER", "createWorkout: ")


        auth = Auth(this)

        googleSignInLauncher =
            registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
                if (result.resultCode == RESULT_OK) {
                    auth.handleSignInResult(
                        data = result.data,
                        onSuccess = { userId ->

                            viewmodel.loadUser(userId!!)
                            Log.d("LOGIN", "\"LOGIN SUCCESS! userId: $userId\"")

                            lifecycleScope.launch {
//                                try {
//                                    userRepo.updateUserData(
//                                        name = "John Doe",
//                                        age = 30,
//                                        weight = 70.5f,
//                                        height = 175.0f
//                                    )
//                                    Log.d("USER_DATA", "User updated successfully")
//
//                                    val userdata = userRepo.getUserData()
//                                    Log.d("USER_DATA", "User data: ${userdata} ")
//
//                                } catch (e: Exception) {
//                                    Log.e("USER_DATA", "Error fetching workouts", e)
//                                }


//                                try {
//                                    val workout = Workout(
//                                        name = "Push",
//                                        exercises = listOf(
//                                            Exercise(
//                                            name = "Dumbbell Bench Press",
//                                            sets = 3,
//                                            reps = 10),
//                                            Exercise(
//                                                name = "T bar row",
//                                                sets = 3,
//                                                reps = 10),
//                                        )
//                                    )
//
//                                    workoutRepo.addWorkout(workout)
//
//                                    Log.d("WORKOUT_DATA", "WORKOUT updated successfully")
//
//                                    val workouts = workoutRepo.getWorkouts()
//                                    Log.d("WORKOUT_DATA", "User data: ${workouts.first().exercises[0]} ")
//
//                                } catch (e: Exception) {
//                                    Log.e("WORKOUT_DATA", "Error fetching workouts", e)
//                                }


                            }
                        },


                        onError = { error ->
                            /* show error message */
                            println("LOGIN FAILED! ${error.localizedMessage}")
                            Log.e("LOGIN", "LOGIN FAILED! ${error.localizedMessage}")
                        }
                    )
                } else {
                    println("LOGIN CANCELLED")
                    Log.d("LOGIN", "LOGIN CANCELLED")
                }
            }

        setContent {
            FitnessTheme {

                val navController = rememberNavController()
//
                val user by viewmodel.user.collectAsState()

                // 🚀 Navigate when user becomes non-null
                LaunchedEffect(user) {
                    if (user != null) {
                        navController.navigate("home") {
                            popUpTo("login") { inclusive = true }
                        }


                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = "home",
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background),
                    enterTransition = {
                        slideInHorizontally(initialOffsetX = { 1000 }) + fadeIn()
                    },
                    exitTransition = {
                        slideOutHorizontally(targetOffsetX = { -1000 }) + fadeOut()
                    },
                    popEnterTransition = {
                        slideInHorizontally(initialOffsetX = { -1000 }) + fadeIn()
                    },
                    popExitTransition = {
                        slideOutHorizontally(targetOffsetX = { 1000 }) + fadeOut()
                    }
                ) {

                    composable("login") {

                        LoginScreen(
                            onLoginClick = {
                                Log.d("CLICK", "onCreate: ")
                                auth.startGoogleSignIn(
                                    activity = this@MainActivity,
                                    launcher = googleSignInLauncher,
                                    onFailure = {
                                        println("LOGIN FAILED! ${it.localizedMessage}")
                                        Log.e("LOGIN", "LOGIN FAILED! ${it.localizedMessage}")
                                    },
                                )
                            }
                        )

                    }

                    composable(route = "home") {

                        HomeScreen(
                            viewModel = viewmodel,
                            navController = navController
                        )

                    }

                    composable(route = "workout_select") {

                        WorkoutSelectScreen(
                            viewModel = viewmodel,
                            navController = navController
                        )

                    }

                    composable(route = "active_workout") {

                        ActiveWorkoutScreen(
                            viewModel = viewmodel,
                            navController = navController
                        )
                    }
                }

            }
        }
    }
}


@Composable
fun App(name: String, modifier: Modifier = Modifier) {
    Column(
        modifier = Modifier
            .fillMaxSize(1f)
            .background(MaterialTheme.colorScheme.background)
    )
    {

        Text(
            text = "Hello $name!",
            modifier = modifier.fillMaxWidth(1f)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun GreetingPreview() {
    FitnessTheme(darkTheme = false) {
        LoginScreen(onLoginClick = {})
    }
}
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
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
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
import com.example.fitness.ui.screens.LoginScreenContent
import com.example.fitness.ui.screens.WorkoutDetailScreen
import com.example.fitness.ui.screens.WorkoutListScreen
import com.example.fitness.ui.screens.WorkoutSelectScreen
import com.example.fitness.ui.theme.FitnessTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.TimeZone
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

        auth = Auth(this)

        googleSignInLauncher =
            registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->

                if (result.resultCode == RESULT_OK) {
                    auth.handleSignInResult(
                        data = result.data,
                        onSuccess = { userId ->
                            if (userId != null) {
//                                viewmodel.loadUser()

                                Log.d("LOGIN", "\"LOGIN SUCCESS! userId: $userId\"")
                            } else {
                                println("LOGIN FAILED! userId is null")
                                Log.e("LOGIN", "LOGIN FAILED! userId is null")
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

                val workout = viewmodel.currentWorkout.collectAsState()

                Log.d("USER_FRONTEND", "user ${user} workout: ${workout.value}: ")

                LaunchedEffect(user) {
                    user?.let {
                        userRepo.addNewUserToLocalDb() // insert if new
                        workoutRepo.addWorkoutsFromRemoteToLocal() // sync workouts safely
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = if (user != null) "home" else "login",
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
                            viewModel = viewmodel,
                            activity = this@MainActivity,
                            launcher = googleSignInLauncher
                        )
                    }

                    composable(route = "home") {

                        LaunchedEffect(key1 = Unit) {
//                                viewmodel.clearActiveWorkout()
                            viewmodel.fetchStreakData()
//                            viewmodel.fetchAllWorkouts()

                        }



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

                    composable(route = "workout_detail") {
                        WorkoutDetailScreen(
                            viewModel = viewmodel,
                            navController = navController
                        )
                    }

                    composable(route = "workout_list") {
                        LaunchedEffect(key1 = Unit) {
//                            viewmodel.fetchAllWorkouts()
                        }
                        WorkoutListScreen(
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

//@Preview(showBackground = true, showSystemUi = true)
//@Composable
//fun GreetingPreview() {
//    FitnessTheme(darkTheme = false) {
//        LoginScreenContent(
//            onSignUpClick = {a,b,c->},
//            onLoginClick = {a,b->},
//            paddingValues = PaddingValues(),
//            onSignUpWithGoogleClick = {},
//            authState = A
//        )
//    }
//}
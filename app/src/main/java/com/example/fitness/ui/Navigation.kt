package com.example.fitness.ui

import android.util.Log
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.fitness.ui.screens.ActiveWorkoutScreen
import com.example.fitness.ui.screens.HomeScreen
import com.example.fitness.ui.screens.LoginScreen
import com.example.fitness.ui.screens.WorkoutDetailScreen
import com.example.fitness.ui.screens.WorkoutListScreen
import com.example.fitness.ui.screens.WorkoutSelectScreen


@Composable
fun NavGraph(
    navController: NavHostController,
    viewmodel: MainViewModel,
    userRepo: com.example.fitness.data.UserRepository,
    workoutRepo: com.example.fitness.data.WorkoutRepository,
    googleSignInLauncher: androidx.activity.result.ActivityResultLauncher<androidx.activity.result.IntentSenderRequest>,
    activity: androidx.activity.ComponentActivity
){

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
                activity = activity,
                launcher = googleSignInLauncher
            )
        }

        composable(route = "home") {

            LaunchedEffect(key1 = Unit) {
                viewmodel.fetchStreakData()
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



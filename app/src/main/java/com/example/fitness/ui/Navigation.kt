package com.example.fitness.ui

import android.util.Log
import androidx.compose.animation.core.tween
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
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch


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

    val mycoroutineScope = androidx.compose.runtime.rememberCoroutineScope()

    Log.d("USER_FRONTEND", "user ${user} workout: ${workout.value}: ")

    LaunchedEffect(user?.userId) {
        navController.navigate(if (user == null) "login" else "home") {
            popUpTo(navController.graph.id) { inclusive = false }
            launchSingleTop = true
        }
        user?.let {
            userRepo.addNewUserToLocalDb() // insert if new
            workoutRepo.addWorkoutsFromRemoteToLocal() // sync workouts safely
        }
    }

    NavHost(
        navController = navController,
        startDestination = "login",
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { 1000 },
                animationSpec = tween(durationMillis = 600) // <-- slower
            ) + fadeIn(animationSpec = tween(600))
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { -1000 },
                animationSpec = tween(durationMillis = 600)
            ) + fadeOut(animationSpec = tween(600))
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { -1000 },
                animationSpec = tween(durationMillis = 600)
            ) + fadeIn(animationSpec = tween(600))
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { 1000 },
                animationSpec = tween(durationMillis = 600)
            ) + fadeOut(animationSpec = tween(600))
        }
    )
 {

        composable("login") {

            LaunchedEffect(Unit) {
                viewmodel.fetchStreakData()
            }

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



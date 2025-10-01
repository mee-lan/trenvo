package com.example.fitness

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
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.fitness.data.Auth
import com.example.fitness.data.UserRepository
import com.example.fitness.data.WorkoutRepository
import com.example.fitness.ui.MainViewModel
import com.example.fitness.ui.NavGraph
import com.example.fitness.ui.screens.ActiveWorkoutScreen
import com.example.fitness.ui.screens.HomeScreen
import com.example.fitness.ui.screens.LoginScreen
import com.example.fitness.ui.screens.WorkoutDetailScreen
import com.example.fitness.ui.screens.WorkoutListScreen
import com.example.fitness.ui.screens.WorkoutSelectScreen
import com.example.fitness.ui.theme.FitnessTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject


@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private lateinit var auth: Auth
    private lateinit var googleSignInLauncher: ActivityResultLauncher<IntentSenderRequest>

    @Inject
    lateinit var userRepo: UserRepository

    @Inject
    lateinit var workoutRepo: WorkoutRepository

    val viewmodel: MainViewModel by viewModels()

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

                                viewmodel.signUpWithGoogleSuccess()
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
                    viewmodel.signUpWithGoogleCancel()
                    Log.d("LOGIN", "LOGIN CANCELLED")
                }
            }



        setContent {
            FitnessTheme {
                val navController = rememberNavController()
                NavGraph(
                    navController = navController,
                    viewmodel = viewmodel,
                    userRepo = userRepo,
                    workoutRepo = workoutRepo,
                    googleSignInLauncher = googleSignInLauncher,
                    activity = this@MainActivity
                )
            }
        }
    }
}


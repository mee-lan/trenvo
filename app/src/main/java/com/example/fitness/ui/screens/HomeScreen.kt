package com.example.fitness.ui.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Man
import androidx.compose.material3.Card
import androidx.compose.material3.Divider
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.NavOptionsBuilder
import coil.compose.AsyncImage
import com.example.fitness.R
import com.example.fitness.model.User
import com.example.fitness.ui.HomeScreenViewModel
import com.example.fitness.ui.theme.ExtraExtraExtraLargeSize
import com.example.fitness.ui.theme.ExtraExtraLargeSize
import com.example.fitness.ui.theme.ExtraLargeSize
import com.example.fitness.ui.theme.ExtraTinyPadding
import com.example.fitness.ui.theme.FitnessTheme
import com.example.fitness.ui.theme.LargePadding
import com.example.fitness.ui.theme.LargeSize
import com.example.fitness.ui.theme.MediumPadding
import com.example.fitness.ui.theme.MediumSize
import com.example.fitness.ui.theme.SmallPadding
import com.example.fitness.ui.theme.SmallSize
import com.example.fitness.ui.theme.TinyPadding
import com.example.fitness.ui.theme.TinySize
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


@Composable
fun HomeScreen(
    viewModel: HomeScreenViewModel,
    navController: NavController
) {
    val userState = viewModel.user.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    HomeScreenContent(
        user = userState.value,
        onStartNewWorkoutClick = {

            coroutineScope.launch {
                viewModel.createWorkout()
            }
            navController.navigate(
                route = "workout_select",
                navOptions = NavOptions.Builder().setLaunchSingleTop(true).build()
            )
        }
    )
}

@Composable
fun HomeScreenContent(
    modifier: Modifier = Modifier,
    user: User?,
    onStartNewWorkoutClick: () -> Unit
    ) {

    Scaffold { paddingValues ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(
                    top = paddingValues.calculateTopPadding(),
                    bottom = paddingValues.calculateBottomPadding(),
                    start = LargePadding,
                    end = LargePadding
                )
                .padding(top = SmallPadding)
                .fillMaxWidth()
        ) {

            Log.d("HOMESCREEN", " ${user?.userId} ")
            // Main content of the Home Screen goes here
            TopBar(
                userId = user?.userId ?: "",
                imageUrl = user?.photoUrl ?: ""
            )
            Spacer(modifier = Modifier.height(LargePadding))
            Dashboard(
                onStartNewWorkoutClick=onStartNewWorkoutClick
            )
            Spacer(Modifier.height(LargePadding))

            WorkoutsDetail(
                onStartNewWorkoutClick
            )


        }
    }
}

@Composable
fun WorkoutsDetail(
    onStartNewWorkoutClick: () -> Unit
) {

    Column(
//        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Recent Workouts",
            textAlign = TextAlign.Start
        )
        Spacer(Modifier.height(MediumPadding))

        WorkoutCard(
            onStartNewWorkoutClick = {onStartNewWorkoutClick()}
        )
    }
}

@Composable
fun WorkoutCard(
    onStartNewWorkoutClick: () -> Unit
) {

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(1f)
            .height(120.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
//            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(MediumPadding)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(0.9f),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Push",
                    textAlign = TextAlign.Start,
                    style = MaterialTheme.typography.bodyLarge
                )

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .height(MediumSize)
                        .clip(RoundedCornerShape(TinySize))
                        .background(MaterialTheme.colorScheme.primary)

                ) {
                        Text(
                            "Completed",
                            modifier = Modifier.padding(horizontal = SmallPadding),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }


            }

            Spacer(Modifier.height(MediumPadding))

            Row(
                modifier = Modifier.fillMaxWidth(0.9f),
                verticalAlignment = Alignment.CenterVertically
            ){

                Icon(Icons.Default.DateRange,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(SmallSize)
                )

                Spacer(Modifier.width(SmallPadding))

                Text(
                    text = "Sep 22,12:48 PM",
                    textAlign = TextAlign.Start,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(Modifier.height(MediumPadding))

            Row(
                modifier = Modifier.fillMaxWidth(0.9f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "12 Exercises",
                    textAlign = TextAlign.Start,
                    style = MaterialTheme.typography.bodySmall
                )
            }


        }
    }

}


@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PrevHomeScreen() {

    FitnessTheme {
        HomeScreenContent(
            user = User(
                userId = "previewId",
                email = "hello@gmail.com",
                photoUrl = "www.google.com"
            ),
            onStartNewWorkoutClick = {}
        )
    }
}


@Composable
fun Dashboard(
    onStartNewWorkoutClick: ()-> Unit
) {

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Card(
                modifier = Modifier.size(height = 180.dp, width = 120.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(MediumPadding)
                ) {
                    Icon(
                        Icons.Filled.Check,
                        contentDescription = null,
                    )

                    Spacer(modifier = Modifier.height(TinyPadding))

                    Text(
                        text = "0",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleLarge
                    )

                    Spacer(modifier = Modifier.height(TinyPadding))

                    Text(
                        text = "Total Workouts",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium
                    )

                }

            }
        }
        Spacer(modifier = Modifier.height(LargePadding))

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(LargeSize)
//                .size(height = 12.dp, width = 20.dp)

                .clip(RoundedCornerShape(TinySize))
                .background(MaterialTheme.colorScheme.primary)
                .clickable{
                    onStartNewWorkoutClick()
                    Log.d("CLICK", "Sign Up clicked")

                }

            ) {

            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(0.5f)
            ) {
                Icon(
                    Icons.Filled.Add,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .size(SmallSize)
//                    shape=MaterialTheme.shapes.extraLarge
                )
                Spacer(Modifier.width(SmallPadding))
                Text(
                    "Start New Workout",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }


        }
    }

}
@Composable
fun TopBar(
    modifier: Modifier = Modifier,
    userId:String,
    imageUrl: String
    ) {
    Column {
    Row(
        verticalAlignment = Alignment.CenterVertically,
//        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        // Content of the Top Bar goes here
        AsyncImage(
            placeholder = painterResource(R.drawable.ic_launcher_background),
            model = imageUrl,
            contentDescription = null,
            modifier = Modifier
                .clip(CircleShape)
                .size(ExtraExtraLargeSize)
        )

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(1f)
        ) {
            Column(
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "Welcome, Chief",
                    style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(start = MediumPadding)
                )
                Text(
                    text = "Ready to train?",
                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(start = MediumPadding)
                )
            }

            Icon(
                Icons.AutoMirrored.Filled.ExitToApp,
                contentDescription = "Logout",
                modifier = Modifier.padding(end = SmallPadding)
            )
        }
    }
        Spacer(Modifier.height(MediumPadding))
        HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)

    }
}



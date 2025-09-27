package com.example.fitness.ui.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardReturn
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.ChangeHistory
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Man
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material3.Card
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import coil.compose.AsyncImage
import com.example.fitness.R
import com.example.fitness.model.Exercise
import com.example.fitness.model.StreakData
import com.example.fitness.model.User
import com.example.fitness.model.Workout
import com.example.fitness.model.WorkoutSet
import com.example.fitness.ui.HomeScreenViewModel
import com.example.fitness.ui.model.CardData
import com.example.fitness.ui.theme.ExtraExtraLargeSize
import com.example.fitness.ui.theme.ExtraTinySize
import com.example.fitness.ui.theme.FitnessTheme
import com.example.fitness.ui.theme.Gray
import com.example.fitness.ui.theme.LargePadding
import com.example.fitness.ui.theme.LargeSize
import com.example.fitness.ui.theme.MediumPadding
import com.example.fitness.ui.theme.MediumSize
import com.example.fitness.ui.theme.SmallPadding
import com.example.fitness.ui.theme.SmallSize
import com.example.fitness.ui.theme.TinyPadding
import com.example.fitness.ui.theme.TinySize
import com.example.fitness.ui.theme.Tiny_SmallSize
import kotlinx.coroutines.launch
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt


@Composable
fun HomeScreen(
    viewModel: HomeScreenViewModel,
    navController: NavController
) {
    val userState = viewModel.user.collectAsState()
    val recentWorkoutsState = viewModel.recentWorkouts.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    val streakData = viewModel.streakData.collectAsState()
    val allWorkouts = viewModel.allWorkouts.collectAsState()
    val currentWorkout = viewModel.currentWorkout.collectAsState()
    val workoutStarted = currentWorkout.value?.hasStarted ?: false


    Log.d("Streak Data", "streak: $streakData ")

    val thisWeekWorkoutCount = streakData.value?.takeLast(7)?.sumOf { streak ->
        if (streak.isActive) streak.count else 0
    } ?: 0


    val cardData = listOf(
        CardData(
            mainText = "${allWorkouts.value?.size ?: 0}",
            bodyText = if ((allWorkouts.value?.size
                    ?: 0) > 1
            ) "Total Workout" else "Total Workouts",
            icon = Icons.Default.Done
        ),
        CardData(
            mainText = "$thisWeekWorkoutCount",
            bodyText = "This Week",
            icon = Icons.Default.Man
        ),
        CardData(
            mainText = "${(thisWeekWorkoutCount / 6.0 * 100).roundToInt()}%",
            bodyText = "Weekly Goal",
            icon = Icons.Default.ChangeHistory
        )

    )

    Log.d("STK", "HomeScreen: $streakData")
    HomeScreenContent(
        user = userState.value,
        onStartNewWorkoutClick = {
            if (workoutStarted) {
                navController.navigate(route = "active_workout") {
                    launchSingleTop = true
                }
                return@HomeScreenContent
            }

            coroutineScope.launch {
                viewModel.createWorkout()
            }
            navController.navigate(
                route = "workout_select",
                navOptions = NavOptions.Builder().setLaunchSingleTop(true).build()
            )
        },
        recentWorkouts = recentWorkoutsState.value ?: emptyList(),
        streakData = streakData.value ?: emptyList(),
        onCardClick = { index ->

            viewModel.populateWorkoutDetailWithIndex(index)
            navController.navigate(route = "workout_detail") {
                launchSingleTop = true
            }

        },
        totalWorkouts = allWorkouts.value?.size ?: 0,
        cardData = cardData,
        workoutStarted = workoutStarted,
        onViewAllClick = {
            navController.navigate(route = "workout_list") {
                launchSingleTop = true
            }
        }
    )
}

@Composable
fun HomeScreenContent(
    modifier: Modifier = Modifier,
    user: User?,
    workoutStarted: Boolean,
    cardData: List<CardData>,
    recentWorkouts: List<Workout>,
    onStartNewWorkoutClick: () -> Unit,
    onCardClick: (Int) -> Unit,
    streakData: List<StreakData>,
    totalWorkouts: Int,
    onViewAllClick : ()->Unit
) {

    Scaffold { paddingValues ->


        LazyColumn(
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

            item {

                Log.d("HOMESCREEN", " ${user?.userId} ")
                // Main content of the Home Screen goes here
                TopBar(
                    userId = user?.userId ?: "",
                    imageUrl = user?.photoUrl ?: "",
                    workoutStarted = workoutStarted
                )
                Spacer(modifier = Modifier.height(LargePadding))
                Dashboard(
                    onStartNewWorkoutClick = onStartNewWorkoutClick,
                    totalWorkouts = totalWorkouts,
                    cardData = cardData,
                    workoutStarted = workoutStarted
                )
                Spacer(Modifier.height(LargePadding))


                WorkoutActivity(
                    streakData = streakData
                )

                Spacer(Modifier.height(LargePadding))

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()

                ) {
                    Text(
                        text = "Recent Workouts",
                        textAlign = TextAlign.Start,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable{
                            onViewAllClick()
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.List, contentDescription = null, tint = Gray)

                        Spacer(Modifier.width(SmallPadding))

                        Text(
                            text = "View All",
                            textAlign = TextAlign.Start,
                            style = MaterialTheme.typography.bodyMedium)

                    }
                }

                Spacer(Modifier.height(SmallPadding))

            }



            if (recentWorkouts.isEmpty()) {
                item {
                    EmptyWorkoutDetail(
                        onStartNewWorkoutClick = { onStartNewWorkoutClick() }
                    )
                }
            } else {
                itemsIndexed(recentWorkouts) { index, workout ->
                    WorkoutsDetail(
                        onStartNewWorkoutClick = {},
                        workout = workout,
                        onCardClick = {
                            onCardClick(index)
                        }
                    )
                }
            }
//            itemsIndexed(recentWorkouts){item->
//
//            }

//            itemsIndexed(recentWorkouts) {index,workout->

//            }

        }
    }
}

@Composable
fun EmptyWorkoutDetail(
    onStartNewWorkoutClick: () -> Unit
) {

    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth(1f)
//            .padding(LargePadding)
            .clickable {
                onStartNewWorkoutClick()
            }
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(LargePadding)
                .fillMaxWidth(1f)
//            horizontalArrangement = Arrangement.Center,

//            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.AddCircleOutline,
                contentDescription = null
            )
//            Spacer(Modifier.height(SmallPadding))
            Text(
                text = "No recent workouts.\nStart a new workout!",
                modifier = Modifier
                    .fillMaxWidth()
//                    .padding(MediumPadding)
//                    .weight(0.5f)
                ,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Normal)
            )
        }

    }
}

@Composable
fun WorkoutActivity(
    streakData: List<StreakData>
) {

    Row(horizontalArrangement = Arrangement.Start, modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Workout Activity",
            textAlign = TextAlign.Start
        )
    }
    Spacer(Modifier.height(SmallPadding))


    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth(1f)
            .wrapContentHeight()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
//            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(MediumPadding)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(0.9f),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Your Streak",
                    textAlign = TextAlign.Start,
                    style = MaterialTheme.typography.bodyMedium
                )
                Row {
                    Icon(
                        Icons.Outlined.LocalFireDepartment,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(SmallSize)
                    )

                    Text(
                        "Keep Going!",
                        modifier = Modifier.padding(horizontal = SmallPadding),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }


            }

            Spacer(Modifier.height(LargePadding))

            Row(
                modifier = Modifier.fillMaxWidth(0.9f),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    modifier = Modifier.weight(0.1428f),
                    text = "S",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    modifier = Modifier.weight(0.1428f),
                    text = "M",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    modifier = Modifier.weight(0.1428f),
                    text = "T",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    modifier = Modifier.weight(0.1428f),
                    text = "W",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    modifier = Modifier.weight(0.1428f),
                    text = "T",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    modifier = Modifier.weight(0.1428f),
                    text = "F",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    modifier = Modifier.weight(0.1428f),
                    text = "S",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall
                )

            }

            Spacer(Modifier.height(MediumPadding))

            StreakBar(
                streakData = streakData
            )

            Spacer(Modifier.height(SmallPadding))

//            Text(
//                text = "Keep building your streak!",
////                    text = "${workout.exercises.size} Exercises",
//                textAlign = TextAlign.Start,
//                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Normal)
//            )
        }
    }
}


@Composable
fun StreakBar(
//    isActive: List<Boolean>
    streakData: List<StreakData>
) {

    streakData.chunked(7).forEach { streakData ->
        Row(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(vertical = TinyPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        )
        {

            streakData.forEach { box ->
                Column(
                    modifier = Modifier.weight(0.1428f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(Tiny_SmallSize)
                            .clip(RoundedCornerShape(ExtraTinySize))
                            .background(if (box.isActive) Color.Green.copy(alpha = 0.8f) else Color.Gray)

                    )
                }

            }
        }
    }
}
//}

//        Column(
//            modifier = Modifier.weight(0.1428f),
//            horizontalAlignment = Alignment.CenterHorizontally
//        ) {
//            Box(
//                modifier = Modifier
//                    .size(Tiny_SmallSize)
//                    .clip(RoundedCornerShape(ExtraTinySize))
//                    .background(if (isActive[1]) Color.Green.copy(alpha = 0.8f) else Color.Gray)
//            )
//        }
//        Column(
//            modifier = Modifier.weight(0.1428f),
//            horizontalAlignment = Alignment.CenterHorizontally
//        ) {
//            Box(
//                modifier = Modifier
//                    .size(Tiny_SmallSize)
//                    .clip(RoundedCornerShape(ExtraTinySize))
//                    .background(if (isActive[2]) Color.Green.copy(alpha = 0.8f) else Color.Gray)
//            )
//        }
//        Column(
//            modifier = Modifier.weight(0.1428f),
//            horizontalAlignment = Alignment.CenterHorizontally
//        ) {
//            Box(
//                modifier = Modifier
//                    .size(Tiny_SmallSize)
//                    .clip(RoundedCornerShape(ExtraTinySize))
//                    .background(if (isActive[3]) Color.Green.copy(alpha = 0.8f) else Color.Gray)
//            )
//        }
//        Column(
//            modifier = Modifier.weight(0.1428f),
//            horizontalAlignment = Alignment.CenterHorizontally
//        ) {
//            Box(
//                modifier = Modifier
//                    .size(Tiny_SmallSize)
//                    .clip(RoundedCornerShape(ExtraTinySize))
//                    .background(if (isActive[4]) Color.Green.copy(alpha = 0.8f) else Color.Gray)
//
//            )
//        }
//        Column(
//            modifier = Modifier.weight(0.1428f),
//            horizontalAlignment = Alignment.CenterHorizontally
//        ) {
//            Box(
//                modifier = Modifier
//                    .size(Tiny_SmallSize)
//                    .clip(RoundedCornerShape(ExtraTinySize))
//                    .background(if (isActive[5]) Color.Green.copy(alpha = 0.8f) else Color.Gray)
//
//            )
//        }
//        Column(
//            modifier = Modifier.weight(0.1428f),
//            horizontalAlignment = Alignment.CenterHorizontally
//        ) {
//            Box(
//                modifier = Modifier
//                    .size(Tiny_SmallSize)
//                    .clip(RoundedCornerShape(ExtraTinySize))
//                    .background(if (isActive[6]) Color.Green.copy(alpha = 0.8f) else Color.Gray)
//
//            )
//        }
//    }


@Composable
fun WorkoutsDetail(
    onStartNewWorkoutClick: () -> Unit,
    workout: Workout,
    onCardClick: () -> Unit,

    ) {

    Column(
//        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(Modifier.height(SmallPadding))

        WorkoutCard(
            workout = workout,
            onCardClick = { onCardClick() }
        )
    }
}

@Composable
fun WorkoutCard(
    onCardClick: () -> Unit,
    workout: Workout

) {
    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth(1f)
            .height(120.dp)
            .clickable {
                onCardClick()
            }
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
                    text = workout.name,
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
                        text= if (workout.isCompleted) "Completed" else "Incomplete",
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
            ) {

                Icon(
                    Icons.Default.DateRange,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(SmallSize)
                )

                Spacer(Modifier.width(SmallPadding))

                Text(
                    text = DateTimeFormatter.ofPattern("EEE MMM dd, HH:mm a").format(
                        workout.dateTime.toDate().toInstant()
                            .atZone(ZoneId.systemDefault()).toLocalDateTime()
                    ),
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
                    text = "${workout.exercises.size} Exercises",
                    textAlign = TextAlign.Start,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }


    }
    Spacer(Modifier.height(SmallPadding))

//    }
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
            totalWorkouts = 19,
            workoutStarted = true,
            onStartNewWorkoutClick = {},
            streakData = emptyList(),
//            streakData = listOf(
//                StreakData(day = 1, isActive = true),
//                StreakData(day = 2, isActive = false),
//                StreakData(day = 3, isActive = true),
//                StreakData(day = 4, isActive = false),
//                StreakData(day = 5, isActive = false),
//                StreakData(day = 6, isActive = true),
//                StreakData(day = 7, isActive = false),
//                StreakData(day = 1, isActive = true),
//                StreakData(day = 2, isActive = false),
//                StreakData(day = 3, isActive = true),
//                StreakData(day = 4, isActive = false),
//                StreakData(day = 5, isActive = false),
//                StreakData(day = 6, isActive = false),
//                StreakData(day = 7, isActive = false),
//                StreakData(day = 1, isActive = true),
//                StreakData(day = 2, isActive = false),
//                StreakData(day = 3, isActive = true),
//                StreakData(day = 4, isActive = false),
//                StreakData(day = 5, isActive = false),
//                StreakData(day = 6, isActive = false),
//                StreakData(day = 7, isActive = false),
//
//                ),
            onCardClick = {},
//            modifier = TODO(),
            cardData = listOf(
                CardData(
                    mainText = "16",
                    bodyText = "Total Workouts",
                    icon = Icons.Default.Done
                ),
                CardData(mainText = "5", bodyText = "This Week", icon = Icons.Default.Man),
                CardData(
                    mainText = "23%",
                    bodyText = "Weekly Goal",
                    icon = Icons.Default.ChangeHistory
                )
            ),
                recentWorkouts = listOf(
                    Workout(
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
                                index = 1,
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
                    ),
                    Workout(
                        name = "ChestDay",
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
                                index = 1,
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
                ),
            onViewAllClick = {}
            )
    }
}


@Composable
fun Dashboard(
    onStartNewWorkoutClick: () -> Unit,
    totalWorkouts: Int,
    cardData: List<CardData>,
    workoutStarted: Boolean
) {


    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            cardData.forEach { card ->
                Card(
                    modifier = Modifier.size(height = 150.dp, width = 100.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(MediumPadding)
                    ) {
                        Icon(
                            card.icon,
                            contentDescription = null,
                        )

                        Spacer(modifier = Modifier.height(TinyPadding))

                        Text(
                            text = card.mainText,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.titleLarge
                        )

                        Spacer(modifier = Modifier.height(TinyPadding))

                         Text(
                            text = card.bodyText,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                Spacer(modifier = Modifier.width(SmallPadding))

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
                .clickable {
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
                    if (!workoutStarted) Icons.Filled.Add else Icons.AutoMirrored.Filled.KeyboardReturn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .size(SmallSize)
//                    shape=MaterialTheme.shapes.extraLarge
                )
                Spacer(Modifier.width(SmallPadding))
                Text(
                    text = if (!workoutStarted) "Start New Workout" else "Continue Workout",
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
    userId: String,
    imageUrl: String,
    workoutStarted: Boolean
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
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(start = MediumPadding)
                    )
                    Text(
                        text = if (workoutStarted) "You have a workout in progress..." else "Ready to train?",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(start = MediumPadding)
                    )
                }

                Icon(
                    Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = "Logout",
                    modifier = Modifier.padding()
                )
            }
        }
        Spacer(Modifier.height(MediumPadding))
        HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)

    }
}




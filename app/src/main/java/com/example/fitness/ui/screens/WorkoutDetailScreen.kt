package com.example.fitness.ui.screens

import android.annotation.SuppressLint
import android.graphics.Color.alpha
import android.util.Log
import android.widget.ProgressBar
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChangeHistory
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Man
import androidx.compose.material.icons.filled.NotInterested
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.NotInterested
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.fitness.model.Exercise
import com.example.fitness.model.Workout
import com.example.fitness.model.WorkoutSet
import com.example.fitness.ui.HomeScreenViewModel
import com.example.fitness.ui.data.exercises
import com.example.fitness.ui.model.CardData
import com.example.fitness.ui.theme.ExtraLargePadding
import com.example.fitness.ui.theme.ExtraTinySize
import com.example.fitness.ui.theme.FitnessTheme
import com.example.fitness.ui.theme.FitnessThemeColors
import com.example.fitness.ui.theme.Gray
import com.example.fitness.ui.theme.LargePadding
import com.example.fitness.ui.theme.LargeSize
import com.example.fitness.ui.theme.MediumPadding
import com.example.fitness.ui.theme.MediumSize
import com.example.fitness.ui.theme.MediumTinySize
import com.example.fitness.ui.theme.SmallPadding
import com.example.fitness.ui.theme.SmallSize
import com.example.fitness.ui.theme.TinyPadding
import com.example.fitness.ui.theme.TinySize
import com.google.type.DateTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.lang.Math.floorDiv
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.max
import kotlin.time.Duration


@Composable
fun WorkoutDetailScreen(
    viewModel: HomeScreenViewModel,
    navController: NavController
) {
    val workoutState = viewModel.currentWorkout.collectAsState()

    val totalSets = workoutState.value?.exercises?.sumOf { it.noOfSets } ?: 0


    val completedSets = workoutState.value?.exercises?.sumOf { exercise ->
        exercise.sets.count { set ->
            set.isCompleted
        }
    }
    val coroutineScope = rememberCoroutineScope()


    WorkoutDetailScreenContent(
        onBackButtonClick = {
//            viewModel.clearActive
            navController.popBackStack()
        },
        onWorkoutComplete = { duration ->
            coroutineScope.launch {
                viewModel.onWorkoutComplete(duration)
            }

            navController.navigate("home") {
                popUpTo("home") {
                    inclusive = false
                }
                launchSingleTop = true
            }

        },
        workout = workoutState.value ?: Workout(),
        onAddSet = { exerciseIndex ->
            viewModel.addSet(exerciseIndex)
        },
        onDeleteSet = { exerciseIndex ->
            viewModel.removeSet(exerciseIndex = exerciseIndex)
        },
        onUpdateWeight = { weight, setIndex, workoutIndex ->
            viewModel.updateWeight(weight, setIndex = setIndex, exerciseIndex = workoutIndex)
        },
        onUpdateReps = { reps, setIndex, workoutIndex ->
            viewModel.updateReps(reps, setIndex, workoutIndex)
        },
        totalSets = totalSets,
        completedSets = completedSets ?: 0,
        onSetComplete = { setIndex, exerciseIndex ->
            viewModel.completeSet(setIndex, exerciseIndex)
        },
        onAddNewExercise = {
            navController.popBackStack()
        },
        onDeleteWorkout = {
            coroutineScope.launch {
                viewModel.deleteWorkout(workoutState.value?.id)
            }
            navController.popBackStack()

        }
    )

}

@SuppressLint("DefaultLocale")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutDetailScreenContent(
    onBackButtonClick: () -> Unit,
    onWorkoutComplete: (String) -> Unit,
    onAddSet: (Int) -> Unit,
    onDeleteSet: (Int) -> Unit,
    onUpdateWeight: (Float?, Int, Int) -> Unit,
    onUpdateReps: (Int?, Int, Int) -> Unit,
    workout: Workout,
    totalSets: Int,
    completedSets: Int,
    onSetComplete: (Int, Int) -> Unit,
    onDeleteWorkout: () -> Unit,
    onAddNewExercise: () -> Unit
) {
    var timeElapsed by rememberSaveable { mutableStateOf("00:00") }

    val totalVolume: Double = workout.exercises.sumOf { exercise ->
        exercise.sets.sumOf { set ->
            // Calculates the volume for a single set
            if(set.isCompleted) set.reps * set.weight.toDouble() else 0.0
        }
    }

    val cardData = listOf(
        CardData(
            mainText = "$completedSets/$totalSets",
            bodyText = "Sets Completed",
            icon = Icons.Default.Done
        ),
        CardData(mainText = "${workout.exercises.size}", bodyText = "Exercises",icon = Icons.Default.Man),
        CardData(mainText = "$totalVolume", bodyText = "Total Volume",icon = Icons.Default.ChangeHistory)

    )

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = workout.name,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold)
                            )
                            Text(
                                text = DateTimeFormatter.ofPattern("EEE MMM dd, HH:mm a").format(
                                    workout.dateTime.toDate().toInstant()
                                        .atZone(ZoneId.systemDefault()).toLocalDateTime()
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { onBackButtonClick() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Localized description"
                            )
                        }
                    },
                    actions = {
//                    IconButton(onClick = {onFinishWorkoutClick }) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Localized description",
                            modifier = Modifier.clickable {
                                onDeleteWorkout()
                            }
                        )

                        Spacer(Modifier.width(MediumPadding))

                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )

                Spacer(Modifier.height(MediumPadding))

                var progress = 0f

                if (totalSets != 0) {
                    progress = (completedSets.toFloat() / totalSets)
                }


//                Spacer(Modifier.height(LargePadding))

                HorizontalDivider(
                    color = DividerDefaults.color.copy(alpha = 0.5f)
                )
            }
        }
    ) { paddingValues ->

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
//                .animateContentSize(),

        ) {


            item {
                Spacer(Modifier.height(MediumPadding))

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
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Spacer(modifier = Modifier.height(TinyPadding))

                                Text(
                                    text = card.bodyText,
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.bodySmall
                                )

                            }

                        }
                        Spacer(Modifier.width(SmallPadding))
                    }
                }



                Spacer(Modifier.height(LargePadding))

                HorizontalDivider(
                    color = DividerDefaults.color.copy(alpha = 0.5f)
                )

                Spacer(Modifier.height(LargePadding))


                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(1f)
                ) {

                    Text(
                        text = "Exercise Details",
                        textAlign = TextAlign.Start,
                        style = MaterialTheme.typography.titleMedium,
                    )



                    Row(verticalAlignment = Alignment.CenterVertically) {

                        Icon(
                            imageVector = Icons.Outlined.Timer,
                            contentDescription = "Localized description",
                            tint = Gray,
                            modifier = Modifier.size(SmallSize)
                        )
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .height(MediumSize)
                                .clip(RoundedCornerShape(TinySize))
                                .background(FitnessThemeColors.extended.completedBg)

                        ) {
                            Text(
                                "Completed in ${workout.duration}",
                                modifier = Modifier.padding(horizontal = SmallPadding),
                                style = MaterialTheme.typography.bodySmall,
                                color = FitnessThemeColors.extended.completedText
                            )
                        }
                    }

                }

                Spacer(Modifier.height(MediumPadding))


            }
            itemsIndexed(workout.exercises) { index, item ->
                WorkoutDetailCard(
                    exercise = item,
                    onAddSet = {
                        onAddSet(index)
                    },
                    onDeleteSet = {
                        onDeleteSet(index)
                    },
                    onUpdateWeight = { weight, setIndex ->
                        onUpdateWeight(weight, setIndex, index)
                    },
                    onUpdateReps = { reps, setIndex ->
                        onUpdateReps(reps, setIndex, index)
                    },
                    onCompleteSet = { setIndex ->
                        onSetComplete(setIndex, index)
                    }

                )
                Spacer(Modifier.height(MediumPadding))
            }

            item {

                Spacer(Modifier.height(ExtraLargePadding))

//
            }

        }
    }
}

@Composable
fun WorkoutDetailCard(
    exercise: Exercise,
    onAddSet: () -> Unit,
    onDeleteSet: () -> Unit,
    onUpdateReps: (Int?, Int) -> Unit,
    onUpdateWeight: (Float?, Int) -> Unit,
    onCompleteSet: (Int) -> Unit
) {

    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth(1f)
            .wrapContentHeight()
//                        .height(120.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = MediumPadding)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(0.9f),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = exercise.name,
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
                        "Chest",
                        modifier = Modifier.padding(horizontal = SmallPadding),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }


            }

            Spacer(Modifier.height(MediumPadding))


            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth(0.9f)
//                                .padding(TinyPadding)
                ,
                verticalAlignment = Alignment.CenterVertically
            )
            {
                Text(
                    text = "Set",
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(0.25f),
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "Reps",
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(0.25f),

                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "Weight",
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(0.25f),

                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "Done",
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(0.25f),
                    style = MaterialTheme.typography.bodySmall
                )

            }
            Spacer(Modifier.height(MediumPadding))


            exercise.sets.forEachIndexed { index, set ->
                ExerciseDetailRow(
                    set = set,

                    onDeleteSet = { onDeleteSet() },
                    onUpdateReps = { reps ->
                        onUpdateReps(reps, index)
                    },
                    onUpdateWeight = { weight ->
                        onUpdateWeight(weight, index)
                    },
                    onCompleteSet = {
                        onCompleteSet(index)
                    },
                )
            }


            Spacer(Modifier.height(MediumPadding))

            Text(
                text = "Notes:",
                textAlign = TextAlign.Start,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.fillMaxWidth(0.9f)
            )

            Spacer(Modifier.height(SmallPadding))

            TextField(
                value = exercise.note,
                onValueChange = {
//                    newValue ->
//                    repsText = newValue
//                    onUpdateReps(newValue.toIntOrNull())
                },
                placeholder = {
                    Text(
                        text = "",
                        style = MaterialTheme.typography.bodySmall
                    )
                },
                readOnly = true,
                shape = MaterialTheme.shapes.large,
                textStyle = MaterialTheme.typography.bodyMedium,
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                ),
                modifier = Modifier.fillMaxWidth(0.9f)
//                modifier = Modifier.weight(0.25f).padding(TinyPadding)
            )

        }

    }
}

@Composable
fun ExerciseDetailRow(
    set: WorkoutSet,
    onDeleteSet: () -> Unit,
    onUpdateReps: (Int?) -> Unit,
    onUpdateWeight: (Float?) -> Unit,
    onCompleteSet: () -> Unit
) {
    var repsText by remember { mutableStateOf(set.reps.toString()) }
    var weightText by remember { mutableStateOf(set.weight.toString()) }

    Row(
        horizontalArrangement = Arrangement.SpaceEvenly,
        modifier = Modifier.fillMaxWidth(0.9f),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // --- Set Number + Delete ---
        Row(
            modifier = Modifier.weight(0.25f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            Text(set.setNumber.toString())
        }


        Text(
            text = "${set.reps}",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .weight(0.25f)
                .padding(TinyPadding)
        )

        // --- Weight field ---
        Text(
            text = "${set.weight}",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .weight(0.25f)
                .padding(TinyPadding)
        )

        // --- Done button ---
        Icon(
            if (set.isCompleted) Icons.Default.Done else Icons.Outlined.NotInterested,
            contentDescription = null,
            Modifier.weight(0.25f),
            tint = Gray
        )
    }
}


@Preview(showSystemUi = true)
@Composable
private fun PreviewActiveWorkout() {
    FitnessTheme {
        WorkoutDetailScreenContent(
            onBackButtonClick = {},
            onWorkoutComplete = {},
            workout = Workout(name = "Hello", exercises = exercises),
            onAddSet = {},
            onDeleteSet = {},
            onUpdateReps = { a, b, c ->

            },
            onUpdateWeight = { a, b, c ->
                print(a)
            },
            totalSets = 9,
            completedSets = 6,
            onSetComplete = { a, b -> },
            onAddNewExercise = {},
            onDeleteWorkout = {}
        )

    }
}
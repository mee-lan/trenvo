package com.example.fitness.ui.screens

import android.annotation.SuppressLint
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.example.fitness.ui.MainViewModel
import com.example.fitness.ui.data.exercises
import com.example.fitness.ui.model.ScreenState
import com.example.fitness.ui.theme.ExtraLargePadding
import com.example.fitness.ui.theme.ExtraLargeSize
import com.example.fitness.ui.theme.FitnessTheme
import com.example.fitness.ui.theme.LargePadding
import com.example.fitness.ui.theme.LargeSize
import com.example.fitness.ui.theme.MediumPadding
import com.example.fitness.ui.theme.MediumSize
import com.example.fitness.ui.theme.SmallPadding
import com.example.fitness.ui.theme.SmallSize
import com.example.fitness.ui.theme.TinyPadding
import com.example.fitness.ui.theme.TinySize
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.ZoneId


@Composable
fun ActiveWorkoutScreen(
    viewModel: MainViewModel,
    navController: NavController
) {
    val workoutState = viewModel.currentWorkout.collectAsState()

    val screenState = viewModel.screenState.collectAsState()

    val totalSets  = workoutState.value?.exercises?.sumOf { it.noOfSets } ?: 0



    val completedSets = workoutState.value?.exercises?.sumOf { exercise ->
        exercise.sets.count { set ->
            set.isCompleted
        }
    }
    val isCompleted = workoutState.value?.exercises?.all { exercise ->
        exercise.sets.all { set ->
            set.isCompleted
        }
    } ?: false
    val coroutineScope = rememberCoroutineScope()


    ActiveWorkoutScreenContent(
        onBackButtonClick = {
//            viewModel.clearActive
            navController.popBackStack()
        },
        onWorkoutComplete = {duration->
            coroutineScope.launch {
                viewModel.onWorkoutComplete(duration, isCompleted)

                navController.navigate("home") {
                    popUpTo("home") {
                        inclusive = false
                    }
                    launchSingleTop = true
                }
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
            viewModel.updateWeight(weight, setIndex=setIndex, exerciseIndex =  workoutIndex)
        },
        onUpdateReps = { reps, setIndex, workoutIndex ->
            viewModel.updateReps(reps=reps, setIndex=setIndex, exerciseIndex = workoutIndex)
        },
        totalSets = totalSets,
        completedSets = completedSets?:0,
        onSetComplete = {setIndex,exerciseIndex->
            viewModel.completeSet(setIndex,exerciseIndex)
        },
        onAddNewExercise = {
            navController.popBackStack()
        },
        onUpdateNote = {
            note,exerciseIndex->
            viewModel.updateExerciseNote(note,exerciseIndex)
        }
    )

    if (screenState.value is ScreenState.Loading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.4f)),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(modifier = Modifier.size(ExtraLargeSize))
        }
    }

}

@SuppressLint("DefaultLocale")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveWorkoutScreenContent(
    onBackButtonClick: ()->Unit,
    onWorkoutComplete: (String) -> Unit,
    onAddSet : (Int)->Unit,
    onDeleteSet : (Int)->Unit,
    onUpdateWeight : (Float?,Int,Int)->Unit,
    onUpdateReps : (Int?,Int,Int)->Unit,
    onUpdateNote : (String,Int)->Unit,
    workout: Workout,
    totalSets:Int,
    completedSets:Int,
    onSetComplete: (Int,Int)->Unit,
    onAddNewExercise: ()->Unit
    ) {
    var timeElapsed by rememberSaveable { mutableStateOf("00:00") }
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
                                text = "${completedSets}/${totalSets} Sets Completed",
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
                            imageVector = Icons.Outlined.Timer,
                            contentDescription = "Localized description"
                        )

                        Spacer(Modifier.width(SmallPadding))



                        LaunchedEffect(Unit) {
                            while (true) {
                                val now = LocalDateTime.now()
                                val firebaseTime = workout.dateTime.toDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime()
                                val duration = java.time.Duration.between(firebaseTime, now)

                                val minutes = duration.toMinutes()
                                val seconds = duration.seconds % 60

                                timeElapsed = String.format("%02d:%02d", minutes, seconds)

                                delay(1000) // update every second
                            }
                        }

                        Text(
                            text = timeElapsed,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(Modifier.width(MediumPadding))

                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )

                Spacer(Modifier.height(MediumPadding))

                var progress =0f

                if (totalSets != 0) {
                    progress = (completedSets.toFloat() / totalSets)
                }

                LinearProgressIndicator(
                    progress = {
                        progress

                    },
                    color = ProgressIndicatorDefaults.circularColor,
                    trackColor = ProgressIndicatorDefaults.linearTrackColor,
                    strokeCap = ProgressIndicatorDefaults.LinearStrokeCap,
                    drawStopIndicator = {},
                    gapSize = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = SmallPadding)
                )

                Spacer(Modifier.height(LargePadding))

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
                itemsIndexed(workout.exercises) {index,item->
                ActiveWorkoutCard(
                    exercise = item,
                    onAddSet = {
                        onAddSet(index)
                    },
                    onDeleteSet={
                        onDeleteSet(index)
                    },
                    onUpdateWeight = {weight,setIndex->
                        onUpdateWeight(weight,setIndex,index)
                    },
                    onUpdateReps = { reps,setIndex->
                        onUpdateReps(reps,setIndex,index)
                    },
                    onCompleteSet = {setIndex->
                        onSetComplete(setIndex,index)
                    },
                    onUpdateNote = {note->
                        onUpdateNote(note,index)
                    }

                )
                Spacer(Modifier.height(MediumPadding))
            }

            item {
                AddExerciseButton(
                    onAddNewExercise = {onAddNewExercise()}
                )
                Spacer(Modifier.height(ExtraLargePadding))

                WorkoutCompleteButton(
                    onWorkoutComplete = {
                        onWorkoutComplete(timeElapsed)
                    }
                )
            }

        }
    }
}

@Composable
fun AddExerciseButton(
    onAddNewExercise:()-> Unit

) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .height(LargeSize)
//                .size(height = 12.dp, width = 20.dp)

            .clip(RoundedCornerShape(TinySize))
            .background(MaterialTheme.colorScheme.primary)
            .clickable {
                onAddNewExercise()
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
                "Add Exercise",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }

    }
}

@Composable
fun WorkoutCompleteButton(
    onWorkoutComplete : ()->Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(TinySize))
            .height(LargeSize)
//                .size(height = 12.dp, width = 20.dp)

            .clip(RoundedCornerShape(TinySize))
            .background(MaterialTheme.colorScheme.onPrimary)
            .clickable {
                onWorkoutComplete()
            }

    ) {

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(0.5f)
        ) {
            Icon(
                Icons.Filled.DoneAll,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(SmallSize)
//                    shape=MaterialTheme.shapes.extraLarge
            )
            Spacer(Modifier.width(SmallPadding))
            Text(
                "Finish Workout",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

    }
}

@Composable
fun ActiveWorkoutCard(
    exercise: Exercise,
    onAddSet: () -> Unit,
    onDeleteSet: ()-> Unit,
    onUpdateReps : (Int?,Int)->Unit,
    onUpdateWeight : (Float?,Int)->Unit,
    onCompleteSet: (Int)->Unit,
    onUpdateNote : (String)->Unit

//    sets:Int
) {

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(1f)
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
                        exercise.type,
                        modifier = Modifier.padding(horizontal = SmallPadding),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }


            }

            Spacer(Modifier.height(MediumPadding))


            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier
                    .fillMaxWidth(0.9f)
//                                .padding(TinyPadding)
                ,
                verticalAlignment = Alignment.CenterVertically
            )
            {
                Text(
                    text = "Set",
                    textAlign = TextAlign.Start,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "Reps",
                    textAlign = TextAlign.Start,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "Weight",
                    textAlign = TextAlign.Start,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "Done",
                    textAlign = TextAlign.Start,
                    style = MaterialTheme.typography.bodySmall
                )

            }

            exercise.sets.forEachIndexed { index, set ->
                ExerciseRow(
                    set=set,

                    onDeleteSet = { onDeleteSet() },
                    onUpdateReps = {reps->
                        onUpdateReps(reps,index)
                    },
                    onUpdateWeight = {weight->
                        onUpdateWeight(weight,index)
                    },
                    onCompleteSet = {
                        onCompleteSet(index)
                    },
                )
            }

            AddNotes(
                onUpdateNote = { note ->
                    onUpdateNote(note)
                },
                note = exercise.note
            )


            Spacer(Modifier.height(MediumPadding))

            AddSetButton(
                onAddSet = {
                    onAddSet()
                }
            )

        }

    }
}

@Composable
fun AddNotes(
    onUpdateNote : (String)->Unit,
    note:String,
) {
    var notesText by remember { mutableStateOf(note) }
    Text(
        text = "Notes:",
        textAlign = TextAlign.Start,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.fillMaxWidth(0.9f)
    )

    Spacer(Modifier.height(SmallPadding))

    TextField(
        value = notesText,
        onValueChange = {
                    notesText = it
                    onUpdateNote(it)
        },
        placeholder = {
            Text(
                text = "Add any note...",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodySmall
            )
        },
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

@Composable
fun AddSetButton(
    onAddSet : ()->Unit
) {


    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth(0.9f)
            .height(LargeSize)
//                .size(height = 12.dp, width = 20.dp)

            .clip(RoundedCornerShape(TinySize))
            .background(MaterialTheme.colorScheme.primary)
            .clickable {
                onAddSet()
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
                "Add Set",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }

    }
}
@Composable
fun ExerciseRow(
    set: WorkoutSet,
    onDeleteSet : ()-> Unit,
    onUpdateReps : (Int?)->Unit,
    onUpdateWeight : (Float?)->Unit,
    onCompleteSet: ()->Unit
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
            Icon(Icons.Default.DeleteOutline, contentDescription = null, Modifier.clickable { onDeleteSet() })
        }

        // --- Reps field ---
        TextField(
            value = repsText,
            onValueChange = { newValue ->
                repsText = newValue
                onUpdateReps(newValue.toIntOrNull())
            },
            singleLine = true,
            readOnly = if (set.isCompleted) true else false,
            shape = MaterialTheme.shapes.large,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = MaterialTheme.typography.bodyMedium,
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
            modifier = Modifier.weight(0.25f).padding(TinyPadding)
        )

        // --- Weight field ---
        TextField(
            value = weightText,
            onValueChange = { newValue ->
                weightText = newValue
                onUpdateWeight(newValue.toFloatOrNull())
            },
            singleLine = true,
            readOnly = if (set.isCompleted) true else false,
            shape = MaterialTheme.shapes.large,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = MaterialTheme.typography.bodyMedium,
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
            modifier = Modifier.weight(0.25f).padding(TinyPadding)
        )

        // --- Done button ---
        Button(
            onClick = {
                onCompleteSet()
            },
            modifier = Modifier.weight(0.25f).padding(TinyPadding),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (set.isCompleted) Color.Transparent else MaterialTheme.colorScheme.primary,
                contentColor = if (set.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Icon(Icons.Default.Done, contentDescription = null)
        }
    }
}


@Preview(showSystemUi = true)
@Composable
private fun PreviewActiveWorkout() {
    FitnessTheme {
        ActiveWorkoutScreenContent(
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
            onSetComplete = {a,b->},
            onAddNewExercise = {},
            onUpdateNote = {a,b->}
        )

    }
}

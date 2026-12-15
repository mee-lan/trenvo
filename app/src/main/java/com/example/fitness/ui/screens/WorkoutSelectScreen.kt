package com.example.fitness.ui.screens

import android.R.attr.onClick
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.BottomSheetScaffoldState
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.fitness.model.Exercise
import com.example.fitness.ui.MainViewModel
import com.example.fitness.ui.data.exercises
import com.example.fitness.ui.theme.ExtraExtraLargeSize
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
import kotlinx.coroutines.launch

@Composable
fun WorkoutSelectScreen(
    viewModel: MainViewModel,
    navController: NavController
) {
    val userState = viewModel.user.collectAsState()
    val workoutState = viewModel.currentWorkout.collectAsState()
    val filteredExercises = viewModel.filteredExercises.collectAsState()
    val isNameEmpty = workoutState.value?.name?.isEmpty() == true
    val isSelectedExercisesEmpty = workoutState.value?.exercises?.isEmpty() == true
    val coroutineScope= rememberCoroutineScope()
    WorkoutSelectScreenContent(
        onBackButtonClick = {
            navController.popBackStack()
        },
        onStartWorkoutClick = {
            if (!isNameEmpty and !isSelectedExercisesEmpty) {

                // Prevent again restarting the Timer if use accidentally goes back
                if (workoutState.value?.hasStarted==false) {
                    viewModel.startWorkout()
                }

                navController.navigate("active_workout")
            }
        },
        onWorkoutNameChange = { workoutName->
            coroutineScope.launch {
                viewModel.updateWorkoutName(workoutName)
            }
        },
        workoutName = workoutState.value?.name?: "",
        onAddExercise = {exerciseIndex->

            //sends the index of exercise defined in ExerciseTypes.kt
//            filteredExercises.value.plus(filteredExercises.value[exerciseIndex])
            viewModel.addExercise(exerciseIndex)
        },
        activeExercises = workoutState.value?.exercises ?: emptyList(),
        onRemoveExercise = {exerciseIndex->
            viewModel.removeSelectedExercise(exerciseIndex)
        },
        onSearchValueChange = {
            viewModel.updateExerciseSearchField(it)
        },
        filteredExercises = filteredExercises.value,
        isNameEmpty = isNameEmpty,
        isSelectedExerciseEmpty = isSelectedExercisesEmpty,
        onCreateCustomWorkoutClick = { exerciseName, exerciseType ->
            viewModel.createCustomExercise(exerciseName, exerciseType)
        },
        onDeleteExercise ={ exerciseIndex->
            viewModel.deleteCustomExercise(exerciseIndex)
        }
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutSelectScreenContent(
    onBackButtonClick: ()->Unit,
    onStartWorkoutClick: () -> Unit,
    onWorkoutNameChange : (String)-> Unit,
    onAddExercise: (Int)->Unit,
    onRemoveExercise: (Int) -> Unit,
    onSearchValueChange : (String) ->Unit,
    workoutName: String,
    activeExercises: List<Exercise>,
    filteredExercises: List<Exercise>,
    isNameEmpty: Boolean,
    isSelectedExerciseEmpty: Boolean,
    onDeleteExercise: (Int)->Unit,
    onCreateCustomWorkoutClick: (exerciseName: String, exerciseType: String)-> Unit,

) {
    var showBottomSheet by remember { mutableStateOf(false) }
    val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current

    Scaffold(
        floatingActionButton
        = {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(ExtraExtraLargeSize)
                    .clip(RoundedCornerShape(SmallSize))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.9f))
                    .clickable {
                        showBottomSheet = true
                    }
                    ) {
                Icon(
                    Icons.Filled.Create,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .size(SmallSize)
//                    shape=MaterialTheme.shapes.extraLarge
                )
            }

        },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Create Workout",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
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
                    IconButton(onClick = { onStartWorkoutClick() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Localized description",
                            tint = if (isNameEmpty or isSelectedExerciseEmpty) Color.Transparent.copy(alpha = 0.5f) else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        }
    ) { paddingValues ->

        val exercises = exercises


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
//                    .wrapContentHeight()
//                .scrollable()
        ) {

//            var filteredExercises: List<Exercise> = exercises

            item {
                NameBar(
                    onWorkoutNameChange = { it ->
                        onWorkoutNameChange(it)
                    },
                    workoutName = workoutName
                )




                if (!activeExercises.isEmpty()) {

                    Spacer(Modifier.height(MediumPadding))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Text(
                            "Selected Workout",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Spacer(Modifier.height(SmallPadding))

                    activeExercises.forEachIndexed { index, exercise ->
                        SelectedExerciseCard(
                            onRemoveExercise = { onRemoveExercise(index) },
                            exercise = exercise
                        )
                        Spacer(Modifier.height(SmallPadding))
                    }
                }

                Spacer(Modifier.height(MediumPadding))




                MySearchBar(
                    onSearchValueChange = {
                        onSearchValueChange(it)
                    }
                )

                Spacer(Modifier.height(LargePadding))
            }



            Log.d("Filter", "WorkoutSelectScreenContent: $filteredExercises")
            itemsIndexed(filteredExercises) { index, item->

                WorkoutSelectCard(
                    exerciseName = item.name,
                    exerciseType = item.type,
                    onAddExercise = {
                        onAddExercise(item.index)
                    },
                    onDeleteExercise = {
                        if (item.isCustom) {
                            onDeleteExercise(item.index)
                            Toast.makeText(context, "Successfully Deleted!", Toast.LENGTH_SHORT)
                                .show()
                        }

                        else {
                            Toast.makeText(context, "Only User Created Exercises Could Be Deleted!", Toast.LENGTH_SHORT).show()
                        }

                    }
                )

                Spacer(modifier = Modifier.height(SmallPadding))
            }

            item {

//                    CreateCustomWorkoutButton(
//                        onCreateCustomWorkoutClick = {
//                            Log.d("CLICK", "CreateCustomWorkoutButton: clicked")
//                        }
//                    )

                    Spacer(Modifier.height(MediumPadding))
                    StartWorkoutButton(
                        onStartWorkoutClick = {
                            onStartWorkoutClick()
                        }
                    )

            }


        }
    }

    if (showBottomSheet) {
        BottomSheetContent(
            sheetState = bottomSheetState,
            onDismissBottomSheet = {
                showBottomSheet = false
            },
            onCreateCustomWorkoutClick = {exerciseName, exerciseType ->
                showBottomSheet = false
                onCreateCustomWorkoutClick(exerciseName,exerciseType)
            }
        )
    }
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomSheetContent(
    sheetState : SheetState,
    onDismissBottomSheet: ()->Unit,
    onCreateCustomWorkoutClick : (exerciseName: String, exerciseType: String)-> Unit,

    ) {
    var exerciseName by remember { mutableStateOf("") }
    var exerciseType by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = {
            onDismissBottomSheet()
        },
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MediumPadding),
        ) {
            Text(
                text = "Create Custom Exercise",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(Modifier.height(MediumPadding))

            Text(
                text = "Exercise Name",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(SmallPadding))

            TextField(
                modifier = Modifier.fillMaxWidth(),
                value =exerciseName,
                onValueChange = {
                    exerciseName = it
                },
                shape = MaterialTheme.shapes.medium,
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                ),
                placeholder = {
                    Text(
                        "e.g. Incline Push Ups, Barbell Rows",
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
            )

            Spacer(Modifier.height(SmallPadding))

            Text(
                text = "Target Muscle Group",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(SmallPadding))

            TextField(
                modifier = Modifier.fillMaxWidth(),
                value = exerciseType,
                onValueChange = {
                    exerciseType=it
                },
                shape = MaterialTheme.shapes.medium,
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                ),
                placeholder = {
                    Text(
                        "e.g. Chest, Shoulders",
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
            )
            Spacer(Modifier.height(MediumPadding))

            SubmitNewWorkout(
                onCreateCustomWorkoutClick = {
                    onCreateCustomWorkoutClick(exerciseName,exerciseType)
                }
            )
        }

    }
}

@Composable
fun SubmitNewWorkout(onCreateCustomWorkoutClick: ()-> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .height(LargeSize)
//                .size(height = 12.dp, width = 20.dp)

            .clip(RoundedCornerShape(TinySize))
            .background(MaterialTheme.colorScheme.primary)
            .clickable {
                onCreateCustomWorkoutClick()
                Log.d("CLICK", "Sign Up clicked")

            }

    ) {

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(0.5f)
        ) {
            Icon(
                Icons.Filled.Create,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .size(SmallSize)
//                    shape=MaterialTheme.shapes.extraLarge
            )
            Spacer(Modifier.width(SmallPadding))
            Text(
                "Create Custom Exercise",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }


    }
}

@Composable
fun SelectedExerciseCard(
    onRemoveExercise : ()-> Unit,
    exercise: Exercise,
) {



    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth(1f)
            .clickable {
                onRemoveExercise()
            },

        ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MediumPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
//            verticalArrangement = Arrangement.SpaceBetween,
//            verticalArrangement = Arrangement.Bottom

        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth(1f)
                    .padding(top = SmallPadding),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    verticalArrangement = Arrangement.Center,

//                    modifier = Modifier.fillMaxSize()
//                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = exercise.name,
                        textAlign = TextAlign.Start,
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(Modifier.height(SmallPadding))

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .height(SmallSize)
                            .clip(RoundedCornerShape(TinySize))
                            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 2f))

                    ) {
                        Text(
                            exercise.type,
                            modifier = Modifier.padding(horizontal = SmallPadding),
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                            color = MaterialTheme.colorScheme.onTertiary
                        )
                    }
                }

                Icon(
                    Icons.Default.RemoveCircleOutline,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(SmallSize)
                )


            }

//            Spacer(Modifier.height(MediumPadding))

            Spacer(Modifier.height(SmallPadding))

        }
    }

}


@Composable
fun WorkoutSelectCard(
        exerciseName : String,
        exerciseType: String,
        onAddExercise:()->Unit,
        onDeleteExercise:()->Unit


) {
    var longPressActive by remember { mutableStateOf(false) }


    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth(1f)
            .combinedClickable(
                onClick = {
                    longPressActive=false
                  },
                onLongClick = {
                    longPressActive=true
                }
            )

    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MediumPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
//            verticalArrangement = Arrangement.SpaceBetween,
//            verticalArrangement = Arrangement.Bottom

        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth(1f)
                    .padding(top = SmallPadding)
                ,
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    verticalArrangement = Arrangement.Center,

//                    modifier = Modifier.fillMaxSize()
//                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = exerciseName,
                        textAlign = TextAlign.Start,
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(Modifier.height(SmallPadding))

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .height(SmallSize)
                            .clip(RoundedCornerShape(TinySize))
                            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 2f))

                    ) {
                        Text(
                            exerciseType,
                            modifier = Modifier.padding(horizontal = SmallPadding),
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                            color = MaterialTheme.colorScheme.onTertiary
                        )
                    }
                }

                Icon(
                    if (longPressActive) Icons.Default.Delete else Icons.Default.Add,
                    contentDescription = null,
                    tint = if (longPressActive) Color.Red else Color.Gray,
                    modifier = Modifier
                        .size(MediumSize)
                        .combinedClickable(
                            onClick = {
                                if (!longPressActive) onAddExercise() else onDeleteExercise()
                                longPressActive=false
                            },
                            onLongClick = {
                                longPressActive=true
                            }
                        )
                )


            }

            Spacer(Modifier.height(MediumPadding))

            Row(
                modifier = Modifier.fillMaxWidth(0.9f),
                verticalAlignment = Alignment.CenterVertically
            ) {


            }
//
//            Spacer(Modifier.width(SmallPadding))
//
//            Text(
//                text = "Sep 22,12:48 PM",
//                textAlign = TextAlign.Start,
//                style = MaterialTheme.typography.bodySmall
//            )
        }

//        Spacer(Modifier.height(MediumPadding))

//        Row(
//            modifier = Modifier.fillMaxWidth(0.9f),
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            Text(
//                text = "12 Exercises",
//                textAlign = TextAlign.Start,
//                style = MaterialTheme.typography.bodySmall
//            )
//        }

    }
}


@Composable
fun MySearchBar(
    onSearchValueChange : (String)->Unit,
    searchString: String =""
    ){


    var query by remember { mutableStateOf(searchString) }


    Row(
        modifier=Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        Text(
            "Add Exercises",
            style = MaterialTheme.typography.bodyMedium
        )
    }
    Spacer(Modifier.height(TinyPadding))


    TextField(
        value = query,
        onValueChange = {it->
            query=it
            onSearchValueChange(it)
        },
        textStyle = MaterialTheme.typography.bodyMedium,
        shape = MaterialTheme.shapes.medium,
        placeholder = {
            Text(
                "Search Exercises",
                style = MaterialTheme.typography.bodyMedium
            )
        },
        leadingIcon = {
            Icon(Icons.Filled.Search, contentDescription = null, tint = Gray)
        },


        modifier = Modifier
            .fillMaxWidth(),

        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        )
    )
}

@Composable
fun NameBar(
    workoutName: String,
    onWorkoutNameChange: (String)-> Unit
) {
    Row(
        modifier=Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        Text(
            "Workout Name",
            style = MaterialTheme.typography.bodyMedium
        )
    }
    Spacer(Modifier.height(TinyPadding))
    TextField(
        value = workoutName,
        onValueChange = {it->
            onWorkoutNameChange(it)
        },

        textStyle = MaterialTheme.typography.bodyMedium,
        shape = MaterialTheme.shapes.medium,
        placeholder = {
            Text(
                "e.g. pull day, push day",
                style = MaterialTheme.typography.bodyMedium
            )
        },


        modifier = Modifier
            .fillMaxWidth(),

        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        )
    )

}


    @Composable
    fun StartWorkoutButton(
        onStartWorkoutClick : ()->Unit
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
                    onStartWorkoutClick()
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
                    "Start Workout",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }


        }
    }



@Preview(showSystemUi = true)
@Composable
private fun PrevWorkoutSelect() {
    FitnessTheme {
        WorkoutSelectScreenContent(
            onBackButtonClick = {},
            onStartWorkoutClick = {},
            onWorkoutNameChange = {},
            workoutName = "",
            onAddExercise = {},
            onRemoveExercise = {},
            activeExercises = emptyList(),
            onSearchValueChange = {},
            filteredExercises = listOf(Exercise(name = "Push Ups", type = "Strength")),
            isNameEmpty = true,
            isSelectedExerciseEmpty = true,
            onCreateCustomWorkoutClick = {a,b->},
            onDeleteExercise = {}
        )
    }

}

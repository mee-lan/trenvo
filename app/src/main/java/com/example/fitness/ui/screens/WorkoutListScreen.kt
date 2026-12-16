package com.example.fitness.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChangeHistory
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Man
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.fitness.model.Workout
import com.example.fitness.ui.MainViewModel
import com.example.fitness.ui.model.CardData
import com.example.fitness.ui.theme.FitnessTheme
import com.example.fitness.ui.theme.Gray
import com.example.fitness.ui.theme.LargePadding
import com.example.fitness.ui.theme.MediumPadding
import com.example.fitness.ui.theme.SmallPadding
import com.example.fitness.ui.theme.TinyPadding
import java.util.Locale

@SuppressLint("DefaultLocale")
@Composable
fun WorkoutListScreen(
    viewModel: MainViewModel,
    navController: NavController
) {

    val allWorkouts = viewModel.allWorkouts.collectAsState()
    val filteredWorkouts = viewModel.filteredWorkouts.collectAsState()

    val completedWorkouts = allWorkouts.value?.count { it.isCompleted } ?: 0

    val totalTimeInSeconds = allWorkouts.value
        ?.sumOf { workout ->
            val parts = workout.duration.split(":")
            val minutes = parts.getOrNull(0)?.toIntOrNull() ?: 0
            val seconds = parts.getOrNull(1)?.toIntOrNull() ?: 0
            (minutes * 60) + seconds
        } ?: 0

    val formattedTotal = String.format(
            Locale.getDefault(),
            "%02d:%02d:%02d",
            totalTimeInSeconds / 3600,
            (totalTimeInSeconds % 3600) / 60,
            totalTimeInSeconds % 60
        )

    val totalKiloVolume = allWorkouts.value
        ?.filter { it.isCompleted }
        ?.sumOf { workout ->
            workout.exercises.sumOf { exercise ->
                exercise.sets.sumOf { set ->
                    (set.reps * set.weight) / 1000.toDouble()
                }
            }
        } ?: 0
    val totalKiloVolumeRounded=String.format("%.2f",totalKiloVolume)

    val cardData = listOf(
        CardData(
            mainText = "$completedWorkouts/${allWorkouts.value?.size ?: 0}",
            bodyText = "Completed",
            icon = Icons.Default.Done
        ),
        CardData(
            mainText = "${formattedTotal}h",
            bodyText = "Total Time",
            icon = Icons.Default.Man
        ),
        CardData(
            mainText = "${totalKiloVolumeRounded}K",
            bodyText = "Total Volume",
            icon = Icons.Default.ChangeHistory
        )
    )

    WorkoutListScreenContent(
        onBackButtonClick = {
            navController.popBackStack()
        },
        workouts = allWorkouts.value ?: emptyList(),
        onCardClick = { index ->

            viewModel.populateWorkoutDetailWithIndex(index)
            navController.navigate(route = "workout_detail") {
                launchSingleTop = true
            }
        },
        totalWorkouts = allWorkouts.value?.size ?: 0,
        completedWorkouts = allWorkouts.value?.count { it.isCompleted } ?: 0,
        onSearchValueChange = { search ->
            viewModel.updateWorkoutSearchField(search)
        },
        filteredWorkouts = filteredWorkouts.value ?: emptyList(),
        cardData = cardData
    )

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutListScreenContent(
    workouts: List<Workout>,
    onBackButtonClick: () -> Unit,
    onCardClick: (Int) -> Unit,
    onSearchValueChange: (String) -> Unit,
    totalWorkouts: Int,
    completedWorkouts: Int,
    filteredWorkouts: List<Workout>,
    cardData: List<CardData>

) {
    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "Workouts",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold)
                            )
                            Text(
                                text = "Here are all your workouts",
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
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )

                Spacer(Modifier.height(MediumPadding))

                HorizontalDivider(
                    color = DividerDefaults.color.copy(alpha = 0.5f)
                )
            }
        }
    ) { paddingValues ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = paddingValues.calculateTopPadding(),
                    bottom = paddingValues.calculateBottomPadding() + MediumPadding
                )
                .padding(horizontal = MediumPadding)
        ) {

            item {
                Spacer(Modifier.height(MediumPadding))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                ) {

                    cardData.forEach { card ->
                        Card(
                            modifier = Modifier.size(height = 150.dp, width = 90.dp)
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
                                    style = MaterialTheme.typography.titleSmall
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

                Spacer(Modifier.height(MediumPadding))

                SearchPanel(
                    onSearchValueChange = { search ->
                        onSearchValueChange(search)

                    }
                )
                Spacer(Modifier.height(LargePadding))

            }


            itemsIndexed(filteredWorkouts) { index, workout ->
                WorkoutCard(
                    workout = workout,
                    onCardClick = {
                        onCardClick(index)
                    },
                )
            }
        }
    }
}

@Composable
fun SearchPanel(
    searchString: String = "",
    onSearchValueChange: (String) -> Unit,

    ) {

    var query by remember { mutableStateOf(searchString) }



    TextField(
        value = query,
        onValueChange = { it ->
            query = it
            onSearchValueChange(it)
        },
        textStyle = MaterialTheme.typography.bodyMedium,
        shape = MaterialTheme.shapes.medium,
        placeholder = {
            Text(
                "Search Workouts, Exercises, Date or Time",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodySmall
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


@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PreviewWorkoutListScreenContent() {
    FitnessTheme {
        WorkoutListScreenContent(
            onBackButtonClick = {},
            workouts = listOf(
                Workout(
                    id = 1,
                    name = "Morning Routine",
                    hasStarted = true,
                    duration = "30 mins",
                    isCompleted = true
                ),
                Workout(
                    id = 2,
                    name = "Evening Yoga",
                    hasStarted = true,
                    duration = "45 mins",
                    isCompleted = false
                )
            ),
            totalWorkouts = 10,
            completedWorkouts = 1,

            onCardClick = {},
            onSearchValueChange = {},
            filteredWorkouts = emptyList(),
            cardData = listOf(
                CardData(
                    mainText = "5",
                    bodyText = "Completed",
                    icon = Icons.Default.Done
                ),
                CardData(
                    mainText = "02:30:45",
                    bodyText = "Total Time",
                    icon = Icons.Default.Man
                )
            ))
    }

}
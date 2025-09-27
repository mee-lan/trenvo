package com.example.fitness.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.fitness.model.Workout
import com.example.fitness.ui.HomeScreenViewModel
import com.example.fitness.ui.theme.FitnessTheme
import com.example.fitness.ui.theme.LargePadding
import com.example.fitness.ui.theme.MediumPadding
import com.example.fitness.ui.theme.MediumSize
import com.example.fitness.ui.theme.SmallPadding
import com.example.fitness.ui.theme.SmallSize
import com.example.fitness.ui.theme.TinyPadding
import com.example.fitness.ui.theme.TinySize
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun WorkoutListScreen(
    viewModel: HomeScreenViewModel,
    navController: NavController
) {

    val allWorkouts = viewModel.allWorkouts.collectAsState()

    WorkoutListScreenContent(
        onBackButtonClick = {},
        workouts = allWorkouts.value ?: emptyList(),
        onCardClick = { index ->

            viewModel.populateWorkoutDetailWithIndex(index)
            navController.navigate(route = "workout_detail") {
                launchSingleTop = true
            }
        },
        totalWorkouts = allWorkouts.value?.size ?:0,
        completedWorkouts = allWorkouts.value?.count { it.isCompleted } ?: 0
    )

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutListScreenContent(
    workouts : List<Workout>,
    onBackButtonClick : ()->Unit,
    onCardClick: (Int) -> Unit,
    totalWorkouts:Int,
    completedWorkouts:Int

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
                    actions = {
                        Column(
                            Modifier.padding(horizontal = SmallPadding)
                        ) {
                            Text(
                                "Total Workouts: $totalWorkouts",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                "Completed: $completedWorkouts",
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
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

            item{
                Spacer(Modifier.height(LargePadding))
            }


            itemsIndexed(workouts) { index,workout ->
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

            onCardClick = {}
        )
    }

}
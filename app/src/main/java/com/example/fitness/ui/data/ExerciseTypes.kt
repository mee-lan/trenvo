package com.example.fitness.ui.data

import androidx.compose.ui.graphics.vector.ImageVector
import com.example.fitness.model.Exercise
import com.example.fitness.model.WorkoutSet





val defaultWorkoutSets: () -> List<WorkoutSet> = {
    listOf(
        WorkoutSet(setNumber = 1, reps = 0, weight = 0.0f),
        WorkoutSet(setNumber = 2, reps = 0, weight = 0.0f),
        WorkoutSet(setNumber = 3, reps = 0, weight = 0.0f)
    )
}
val exercises  = listOf<Exercise>(
    Exercise(
        index = 0,
        name = "Bench Press",
        type = "Chest",
        sets =defaultWorkoutSets()
    ),
    Exercise(
        index=1,
        name = "Incline Bench Press",
        type = "Chest",
        sets =defaultWorkoutSets()


    ),
    Exercise(
        index=2,
        name = "Lat Pull Down",
        type = "Back",
        sets =defaultWorkoutSets()

    ),
    Exercise(
        index=3,
        name = "Horizontal Row",
        type = "Back",
        sets =defaultWorkoutSets()

    ),
    Exercise(
        index=4,
        name = "T-Bar Row",
        type = "Back",
        sets =defaultWorkoutSets()

    ),
    Exercise(
        index=5,
        name = "Pull-ups",
        type = "Back",
        sets =defaultWorkoutSets()

    ),
    Exercise(
        index=6,
        name = "Dumbbell Shoulder Press",
        type = "Shoulder",
        sets =defaultWorkoutSets()

    ),
    Exercise(
        index=7,
        name = "Lateral Raises",
        type = "Shoulder",
        sets =defaultWorkoutSets()

    ),
    Exercise(
        index=8,
        name = "Rear Delts Raises",
        type = "Shoulder",
        sets =defaultWorkoutSets()

    ),
    Exercise(
        index=9,
        name = "Bicep Curl",
        type = "Biceps",
        sets =defaultWorkoutSets()

    ),
    Exercise(
        index=10,
        name = "DB Bicep Curl",
        type = "Biceps",
        sets =defaultWorkoutSets()

    ),
    Exercise(
        index=11,
        name = "Hammer Curl",
        type = "Biceps",
        sets =defaultWorkoutSets()

    ),
    Exercise(
        index=12,
        name = "Leg Raises",
        type = "Legs",
        sets =defaultWorkoutSets()

    ),
    Exercise(
        index=13,
        name = "Laying Leg Raises",
        type = "Legs",
        sets =defaultWorkoutSets()

    ),
    Exercise(
        index=14,
        name = "Leg Press",
        type = "Legs",
        sets =defaultWorkoutSets()

    ),
    Exercise(
        index=15,
        name = "Squats",
        type = "Legs",
        sets =defaultWorkoutSets()

    )
)
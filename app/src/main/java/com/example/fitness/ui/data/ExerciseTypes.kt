package com.example.fitness.ui.data

import com.example.fitness.model.Exercise
import com.example.fitness.model.WorkoutSet



val defaultWorkoutSets: () -> List<WorkoutSet> = {
    listOf(
        WorkoutSet(setNumber = 1, reps = 0, weight = 0),
        WorkoutSet(setNumber = 2, reps = 0, weight = 0),
        WorkoutSet(setNumber = 3, reps = 0, weight = 0)
    )
}
val exercises  = listOf<Exercise>(
    Exercise(
        id = 0,
        name = "Bench Press",
        type = "Chest",
        sets =defaultWorkoutSets()
    ),
    Exercise(
        id=1,
        name = "Incline Bench Press",
        type = "Chest",
        sets =defaultWorkoutSets()


    ),
    Exercise(
        id=2,
        name = "Lat Pull Down",
        type = "Back",
        sets =defaultWorkoutSets()

    ),
    Exercise(
        id=3,
        name = "Horizontal Row",
        type = "Back",
        sets =defaultWorkoutSets()

    ),
    Exercise(
        id=4,
        name = "T-Bar Row",
        type = "Back",
        sets =defaultWorkoutSets()

    ),
    Exercise(
        id=5,
        name = "Pull-ups",
        type = "Back",
        sets =defaultWorkoutSets()

    ),
    Exercise(
        id=6,
        name = "Dumbbell Shoulder Press",
        type = "Shoulder",
        sets =defaultWorkoutSets()

    ),
    Exercise(
        id=7,
        name = "Lateral Raises",
        type = "Shoulder",
        sets =defaultWorkoutSets()

    ),
    Exercise(
        id=8,
        name = "Rear Delts Raises",
        type = "Shoulder",
        sets =defaultWorkoutSets()

    ),
    Exercise(
        id=9,
        name = "Bicep Curl",
        type = "Biceps",
        sets =defaultWorkoutSets()

    ),
    Exercise(
        id=10,
        name = "DB Bicep Curl",
        type = "Biceps",
        sets =defaultWorkoutSets()

    ),
    Exercise(
        id=11,
        name = "Hammer Curl",
        type = "Biceps",
        sets =defaultWorkoutSets()

    ),
    Exercise(
        id=12,
        name = "Leg Raises",
        type = "Legs",
        sets =defaultWorkoutSets()

    ),
    Exercise(
        id=13,
        name = "Laying Leg Raises",
        type = "Legs",
        sets =defaultWorkoutSets()

    ),
    Exercise(
        id=14,
        name = "Leg Press",
        type = "Legs",
        sets =defaultWorkoutSets()

    ),
    Exercise(
        id=15,
        name = "Squats",
        type = "Legs",
        sets =defaultWorkoutSets()

    )
)
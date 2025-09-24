package com.example.fitness.model

import com.google.firebase.Timestamp

data class Workout(
    val name: String = "",
    val exercises: List<Exercise> = emptyList(),
    val dateTime: Timestamp = Timestamp.now(), // store as timestamp

)

data class Exercise(
    val id: Int = 0,
    val name: String = "",
    val type: String = "",
    val noOfSets: Int = 3,
    val sets: List<WorkoutSet> = emptyList(),

)


data class WorkoutSet(
    val setNumber: Int = 0,
    val reps: Int = 0,
    val weight: Int =0,
    val isCompleted:Boolean = false
)
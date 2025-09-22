package com.example.fitness.model

import com.google.firebase.Timestamp

data class Workout(
    val name: String = "",
    val exercises: List<Exercise> = emptyList(),
    val date: Timestamp = Timestamp.now(), // store as timestamp

)

data class Exercise(
    val name: String = "",
    val sets: Int = 0,
    val reps: Int = 0
)
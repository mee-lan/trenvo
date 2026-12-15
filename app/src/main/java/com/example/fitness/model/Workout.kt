package com.example.fitness.model

import com.google.firebase.Timestamp

data class Workout(
    val id: Long =0,
    val isCompleted: Boolean =false,
    val name: String = "",
    val exercises: List<Exercise> = emptyList(),
    val hasStarted: Boolean =false,
    val dateTime: Timestamp = Timestamp.now(), // store as timestamp
    val duration: String ="00:00"
)

data class Exercise(
    val index: Int = 0,
    val name: String = "",
    val note: String = "",
    val type: String = "",
    val noOfSets: Int = 3,
    val isCustom: Boolean = false,
    val sets: List<WorkoutSet> = emptyList(),

)


data class WorkoutSet(
    val setNumber: Int = 0,
    val reps: Int = 0,
    val weight: Float =0.0f,
    val isCompleted:Boolean = false
)
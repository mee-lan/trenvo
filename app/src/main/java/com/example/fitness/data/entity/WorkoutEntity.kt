package com.example.fitness.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "workouts")
data class WorkoutEntity (
    @PrimaryKey(autoGenerate = true)val workoutId:Long=0,
    val name: String,
    val dateTime: Long,
    val hasStarted: Boolean,
    val duration:String,
    val isComplete: Boolean
)



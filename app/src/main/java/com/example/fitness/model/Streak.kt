package com.example.fitness.model

data class StreakData(
    val isActive: Boolean=false,
    val dateInMilis: Long=0L,
    val day : Int,
    val workoutCount:Int,
    val exerciseCount:Int,
    val setsCount:Int
)
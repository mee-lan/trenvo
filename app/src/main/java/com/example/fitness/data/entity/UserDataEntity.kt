package com.example.fitness.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_data")
data class UserDataEntity (
    @PrimaryKey val userId: String="",
    val name: String="",
    val age: Int=0,
    val weight: Float?=null, // in kg
    val height: Float?=null  // in cm
)
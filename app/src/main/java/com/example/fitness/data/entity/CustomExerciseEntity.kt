package com.example.fitness.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "custom_exercises")
data class CustomExerciseEntity(
    @PrimaryKey val id: Int = UUID.randomUUID().mostSignificantBits.toInt(),
    val name: String,
    val type: String,
    val ownerId: String,
)
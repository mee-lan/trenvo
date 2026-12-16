package com.example.fitness.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.util.UUID


@Entity(tableName = "exercises", foreignKeys = [ForeignKey(
    entity = WorkoutEntity::class,
    parentColumns = arrayOf("workoutId"),
    childColumns = arrayOf("workoutOwnerId"),
    onDelete = ForeignKey.CASCADE
)])
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true) val exerciseId: Int=0,
    val exerciseIndex: Int,
    val workoutOwnerId: Long=0, // foreign key to WorkoutEntity
    val name: String,
    val type: String,
    val noOfSets: Int,
    val note:String
)


package com.example.fitness.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey


@Entity(tableName = "workouts"
//    ,foreignKeys = [ForeignKey(
//    entity = UserEntity::class,
//    parentColumns = arrayOf("userId"),
//    childColumns = arrayOf("userId"),
//    onDelete = ForeignKey.CASCADE)]
)
data class WorkoutEntity (
    @PrimaryKey(autoGenerate = true)val workoutId:Long=0,
    val name: String,
    val dateTime: Long,
    val hasStarted: Boolean,
    val duration:String,
    val isComplete: Boolean,
    val userId: String // foreign key to UserEntity
)


